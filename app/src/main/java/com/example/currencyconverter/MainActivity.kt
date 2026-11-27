package com.example.currencyconverter

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.currencyconverter.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Écran unique du convertisseur de devises.
 * Toute la saisie passe par le clavier numérique de l'application (pas de clavier système).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var liaison: ActivityMainBinding
    private lateinit var vueModele: ConvertisseurViewModel
    private lateinit var devises: Array<String>

    /** Conversion automatique dès qu'une touche ou une devise change (bonus). */
    private companion object {
        const val CONVERSION_AUTO = true

        /** Passer à true pour utiliser les taux réels de l'API ; false garde les taux du TP. */
        const val UTILISER_TAUX_REELS = false

        const val LONGUEUR_MAX_MONTANT = 10
    }

    /** Taux fixes fournis par le TP, exprimés pour 1 EUR. */
    private val taux = mapOf(
        "EUR" to 1.0,
        "USD" to 1.17,
        "TND" to 3.40,
        "GBP" to 0.87,
        "JPY" to 172.50,
        "CAD" to 1.62
    )

    private var initialisationTerminee = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivityMainBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        vueModele = ViewModelProvider(this)[ConvertisseurViewModel::class.java]
        vueModele.definirTaux(taux)

        remplirSpinners()
        observerEtat()
        installerClavier()
        installerBoutons()
        installerEcouteursDevises()
        initialisationTerminee = true

        if (UTILISER_TAUX_REELS) {
            lifecycleScope.launch {
                val tauxEnLigne = TauxChange.chargerTauxEnLigne(taux)
                vueModele.definirTaux(tauxEnLigne)
                if (vueModele.montant.value != "0") convertirEtAfficher()
            }
        }
    }

    /** Remplit les deux Spinner à partir du string-array du XML. */
    private fun remplirSpinners() {
        devises = resources.getStringArray(R.array.devises)
        val adaptateur = ArrayAdapter(this, android.R.layout.simple_spinner_item, devises)
        adaptateur.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        liaison.spDeviseSource.adapter = adaptateur
        liaison.spDeviseCible.adapter = adaptateur

        // Valeurs par défaut demandées : USD vers EUR.
        liaison.spDeviseSource.setSelection(devises.indexOf(vueModele.deviseSource.value ?: "USD"))
        liaison.spDeviseCible.setSelection(devises.indexOf(vueModele.deviseCible.value ?: "EUR"))
    }

    /** Affiche l'état du ViewModel dans les vues. */
    private fun observerEtat() {
        vueModele.montant.observe(this) { montant ->
            liaison.tvMontant.text = montant
        }
        vueModele.resultat.observe(this) { resultat ->
            liaison.tvResultat.text = resultat
        }
        vueModele.deviseSource.observe(this) { devise ->
            val position = devises.indexOf(devise)
            if (position >= 0 && liaison.spDeviseSource.selectedItemPosition != position) {
                liaison.spDeviseSource.setSelection(position)
            }
        }
        vueModele.deviseCible.observe(this) { devise ->
            val position = devises.indexOf(devise)
            if (position >= 0 && liaison.spDeviseCible.selectedItemPosition != position) {
                liaison.spDeviseCible.setSelection(position)
            }
        }
    }

    /** Relie chaque touche du TableLayout à la fonction de saisie. */
    private fun installerClavier() {
        liaison.btn0.setOnClickListener { ajouterCaractere("0") }
        liaison.btn1.setOnClickListener { ajouterCaractere("1") }
        liaison.btn2.setOnClickListener { ajouterCaractere("2") }
        liaison.btn3.setOnClickListener { ajouterCaractere("3") }
        liaison.btn4.setOnClickListener { ajouterCaractere("4") }
        liaison.btn5.setOnClickListener { ajouterCaractere("5") }
        liaison.btn6.setOnClickListener { ajouterCaractere("6") }
        liaison.btn7.setOnClickListener { ajouterCaractere("7") }
        liaison.btn8.setOnClickListener { ajouterCaractere("8") }
        liaison.btn9.setOnClickListener { ajouterCaractere("9") }
        liaison.btnPoint.setOnClickListener { ajouterCaractere(".") }
        liaison.btnC.setOnClickListener { vueModele.reinitialiser() }
    }

    private fun installerBoutons() {
        liaison.btnConvertir.setOnClickListener {
            val montantSaisi = vueModele.montant.value?.toDoubleOrNull() ?: 0.0
            if (montantSaisi == 0.0) {
                Toast.makeText(this, R.string.erreur_montant_vide, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            convertirEtAfficher()
        }
        liaison.btnInverser.setOnClickListener { inverserDevises() }
    }

    /** Met à jour le ViewModel quand l'utilisateur choisit une devise dans un Spinner. */
    private fun installerEcouteursDevises() {
        val ecouteur = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                vue: View?,
                position: Int,
                identifiant: Long
            ) {
                if (!initialisationTerminee || position !in devises.indices) return
                val deviseChoisie = devises[position]
                if (parent.id == R.id.spDeviseSource) {
                    vueModele.definirDeviseSource(deviseChoisie)
                } else {
                    vueModele.definirDeviseCible(deviseChoisie)
                }
                if (CONVERSION_AUTO || vueModele.resultat.value?.isNotEmpty() == true) {
                    convertirEtAfficher()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        liaison.spDeviseSource.onItemSelectedListener = ecouteur
        liaison.spDeviseCible.onItemSelectedListener = ecouteur
    }

    /**
     * Ajoute un caractère à la fin du montant.
     * Le premier chiffre remplace le « 0 » initial ; un second point est ignoré ;
     * la saisie est limitée à 10 caractères.
     */
    private fun ajouterCaractere(c: String) {
        val montantActuel = vueModele.montant.value.orEmpty()
        if (montantActuel.length >= LONGUEUR_MAX_MONTANT) return
        if (c == "." && montantActuel.contains(".")) return

        val nouveauMontant = if (montantActuel == "0" && c != ".") c else montantActuel + c
        vueModele.definirMontant(nouveauMontant)

        if (CONVERSION_AUTO) {
            convertirEtAfficher()
        } else {
            vueModele.definirResultat("")
        }
    }

    /**
     * Conversion en passant par l'euro (devise pivot) :
     * montant en EUR = montant / taux(source), puis résultat = montant en EUR * taux(cible).
     */
    private fun convertir(montant: Double, source: String, cible: String): Double {
        val tauxCourants = vueModele.taux.value?.takeIf { it.isNotEmpty() } ?: taux
        val tauxSource = tauxCourants[source] ?: 1.0
        val tauxCible = tauxCourants[cible] ?: 1.0
        val montantEnEuros = montant / tauxSource
        return montantEnEuros * tauxCible
    }

    /** Calcule le résultat et l'affiche arrondi à 2 décimales (séparateur '.'). */
    private fun convertirEtAfficher() {
        val montant = vueModele.montant.value?.toDoubleOrNull() ?: return
        val source = vueModele.deviseSource.value.orEmpty()
        val cible = vueModele.deviseCible.value.orEmpty()
        val resultat = convertir(montant, source, cible)
        vueModele.definirResultat(String.format(Locale.US, "%.2f", resultat))
    }

    /** Échange les deux devises puis relance la conversion si un résultat est affiché. */
    private fun inverserDevises() {
        vueModele.inverserDevises()
        if (CONVERSION_AUTO || vueModele.resultat.value?.isNotEmpty() == true) {
            convertirEtAfficher()
        }
    }
}
