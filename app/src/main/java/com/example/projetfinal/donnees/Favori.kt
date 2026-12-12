package com.example.projetfinal.donnees

import androidx.room.*

@Entity(
    tableName = "favori",
    foreignKeys = [ForeignKey(
        entity = Utilisateur::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId")]
)
data class Favori(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val deviseSource: String,
    val montantSource: Double,
    val deviseCible: String,
    val montantCible: Double,
    val dateCreation: Long = System.currentTimeMillis()
)