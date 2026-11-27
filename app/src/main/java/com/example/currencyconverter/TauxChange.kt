package com.example.currencyconverter

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Bonus « taux réels » : récupération des taux par une API publique (sans clé).
 * La devise pivot reste l'euro : l'API renvoie déjà les taux pour 1 EUR.
 * En cas d'erreur réseau, de réponse invalide ou de timeout, les taux fixes du TP sont renvoyés.
 */
object TauxChange {

    private const val URL_API = "https://open.er-api.com/v6/latest/EUR"
    private const val TIMEOUT_MS = 3000

    suspend fun chargerTauxEnLigne(tauxDeRepli: Map<String, Double>): Map<String, Double> =
        withContext(Dispatchers.IO) {
            var connexion: HttpURLConnection? = null
            try {
                connexion = (URL(URL_API).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                }

                if (connexion.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext tauxDeRepli
                }

                val reponse = connexion.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(reponse)
                if (json.optString("result") != "success") {
                    return@withContext tauxDeRepli
                }

                val tauxApi = json.getJSONObject("rates")
                val tauxMisAJour = tauxDeRepli.toMutableMap()
                for (code in tauxDeRepli.keys) {
                    val nouveauTaux = tauxApi.optDouble(code, Double.NaN)
                    if (!nouveauTaux.isNaN() && nouveauTaux > 0.0) {
                        tauxMisAJour[code] = nouveauTaux
                    }
                }
                tauxMisAJour.toMap()
            } catch (exception: Exception) {
                // Pas de réseau ou JSON inattendu : on garde les taux fournis par le TP.
                tauxDeRepli
            } finally {
                connexion?.disconnect()
            }
        }
}
