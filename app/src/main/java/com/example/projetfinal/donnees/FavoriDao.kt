package com.example.projetfinal.donnees

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriDao {
    @Insert
    suspend fun ajouter(favori: Favori): Long

    @Query("SELECT * FROM favori WHERE userId = :userId ORDER BY dateCreation DESC")
    fun favorisDe(userId: Long): Flow<List<Favori>>

    @Query("SELECT * FROM favori WHERE userId = :userId ORDER BY dateCreation DESC")
    suspend fun favorisListe(userId: Long): List<Favori>

    @Delete
    suspend fun supprimer(favori: Favori): Int
}