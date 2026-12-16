package com.example.projetfinal

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.Currency
import java.util.Locale

// 1. Modèle d'un élément renvoyé par /v2/rates
data class TauxV2Item(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)

// 2. Interface Retrofit pointant vers la v2
interface FrankfurterApi {
    @GET("v2/rates")
    suspend fun getTauxDepuisCad(
        @Query("base") base: String = "CAD"
    ): List<TauxV2Item>
}

// 3. Instance unique du client réseau avec la bonne URL (api.frankfurter.dev/)


//https://api.frankfurter.dev/v2/rates?base=CAD
object RetrofitClient {
    val api: FrankfurterApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.frankfurter.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FrankfurterApi::class.java)
    }
}

// 4. Vérifie si le code est une vraie devise nationale officielle (norme ISO 4217)
fun estUneVraieDevisePays(code: String): Boolean {
    val codesExclus = setOf(
        "XAU", "XAG", "XPT", "XPD", "XDR", "XTS", "XXX",
        "BTC", "ETH", "SOL", "XRP", "USDT", "USDC"
    )
    if (code.uppercase(Locale.ROOT) in codesExclus) return false

    return try {
        Currency.getInstance(code.uppercase(Locale.ROOT)) != null
    } catch (e: IllegalArgumentException) {
        false
    }
}

// 5. Récupère automatiquement le nom officiel en français via Android
fun obtenirNomDevise(code: String): String {
    return try {
        val nom = Currency.getInstance(code).getDisplayName(Locale.FRENCH)
        nom.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.FRENCH) else it.toString() }
    } catch (e: Exception) {
        code
    }
}

// 6. Transforme les 2 premières lettres du code en emoji drapeau
fun obtenirDrapeauDevise(code: String): String {
    if (code == "EUR") return "🇪🇺"
    if (code == "XOF" || code == "XAF") return "🌍"

    if (code.length < 2) return "🏳️"
    val codePays = code.substring(0, 2).uppercase(Locale.ROOT)

    if (codePays[0] !in 'A'..'Z' || codePays[1] !in 'A'..'Z') return "🏳️"

    val premierCaractere = Character.codePointAt(codePays, 0) - 0x41 + 0x1F1E6
    val deuxiemeCaractere = Character.codePointAt(codePays, 1) - 0x41 + 0x1F1E6

    return String(Character.toChars(premierCaractere)) + String(Character.toChars(deuxiemeCaractere))
}


// Charge toutes les devises par rapport au CAD, CAD inclus
suspend fun chargerDevises(): List<DeviseInfo> {
    val reponse = RetrofitClient.api.getTauxDepuisCad("CAD")
    val devises = reponse.mapNotNull { item ->
        val code = item.quote.uppercase(Locale.ROOT)
        if (code != "CAD" && item.rate > 0 && estUneVraieDevisePays(code)) {
            DeviseInfo(code, obtenirNomDevise(code), obtenirDrapeauDevise(code), 1.0 / item.rate)
        } else null
    }.toMutableList()
    devises.add(DeviseInfo("CAD", "Dollar canadien", "🇨🇦", 1.0))
    return devises.sortedBy { it.code }
}