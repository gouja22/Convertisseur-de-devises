package com.example.currencyconverter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * Bonus « ViewModel » : l'état de l'écran (montant, devises, résultat et taux)
 * est conservé par le ViewModel et survit à une recréation de l'activité.
 */
class ConvertisseurViewModel : ViewModel() {

    private val _montant = MutableLiveData("0")
    val montant: LiveData<String> = _montant

    private val _deviseSource = MutableLiveData("USD")
    val deviseSource: LiveData<String> = _deviseSource

    private val _deviseCible = MutableLiveData("EUR")
    val deviseCible: LiveData<String> = _deviseCible

    private val _resultat = MutableLiveData("")
    val resultat: LiveData<String> = _resultat

    private val _taux = MutableLiveData<Map<String, Double>>(emptyMap())
    val taux: LiveData<Map<String, Double>> = _taux

    fun definirMontant(nouveauMontant: String) {
        _montant.value = nouveauMontant
    }

    fun definirDeviseSource(devise: String) {
        _deviseSource.value = devise
    }

    fun definirDeviseCible(devise: String) {
        _deviseCible.value = devise
    }

    fun definirResultat(nouveauResultat: String) {
        _resultat.value = nouveauResultat
    }

    fun definirTaux(nouveauxTaux: Map<String, Double>) {
        _taux.value = nouveauxTaux
    }

    /** Remet le montant à « 0 » et vide le résultat (touche C). */
    fun reinitialiser() {
        _montant.value = "0"
        _resultat.value = ""
    }

    /** Échange les deux devises sélectionnées. */
    fun inverserDevises() {
        val ancienneSource = _deviseSource.value.orEmpty()
        _deviseSource.value = _deviseCible.value
        _deviseCible.value = ancienneSource
    }
}
