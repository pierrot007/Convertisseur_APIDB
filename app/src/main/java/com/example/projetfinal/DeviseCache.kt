package com.example.projetfinal

object CacheDevises {
    private var cache: List<DeviseInfo>? = null

    suspend fun obtenir(): List<DeviseInfo> {
        cache?.let { return it }
        val liste = chargerDevises()
        cache = liste
        return liste
    }
}