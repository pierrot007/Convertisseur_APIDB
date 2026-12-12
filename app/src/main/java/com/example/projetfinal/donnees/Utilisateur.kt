package com.example.projetfinal.donnees

import androidx.room.*

enum class Role { USER, INVITE }

@Entity(
    tableName = "utilisateur",
    indices = [Index(value = ["nomUtilisateur"], unique = true)]
)
data class Utilisateur(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nomUtilisateur: String,
    val motDePasseHash: String,
    val sel: String,
    val photoUri: String?,
    val role: Role = Role.USER,
    val nomInviteur: String? = null
)

class Convertisseurs {
    @TypeConverter fun roleVersTexte(role: Role): String = role.name
    @TypeConverter fun texteVersRole(texte: String): Role = Role.valueOf(texte)
}