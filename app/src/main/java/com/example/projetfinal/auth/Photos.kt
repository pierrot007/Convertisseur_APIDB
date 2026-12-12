package com.example.projetfinal.auth

import android.content.Context
import android.net.Uri
import java.io.File

// Copie la photo choisie dans le stockage de l'app et retourne son URI (ou null en cas d'erreur)
fun copierPhotoDansAppli(context: Context, source: Uri, nomFichier: String): String? {
    return try {
        val destination = File(context.filesDir, nomFichier)
        context.contentResolver.openInputStream(source)?.use { entree ->
            destination.outputStream().use { sortie -> entree.copyTo(sortie) }
        } ?: return null
        Uri.fromFile(destination).toString()
    } catch (e: Exception) {
        null
    }
}