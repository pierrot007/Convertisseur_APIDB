package com.example.projetfinal.donnees

import androidx.room.*

@Dao
interface UtilisateurDao {
    @Insert
    suspend fun inserer(utilisateur: Utilisateur): Long

    @Update
    suspend fun modifier(utilisateur: Utilisateur): Int

    @Query("SELECT * FROM utilisateur WHERE nomUtilisateur = :nom LIMIT 1")
    suspend fun parNom(nom: String): Utilisateur?

    @Query("SELECT * FROM utilisateur WHERE id = :id")
    suspend fun parId(id: Long): Utilisateur?
}