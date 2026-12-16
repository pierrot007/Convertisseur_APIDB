package com.example.projetfinal.auth

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Copie une photo (galerie ou caméra) dans le stockage de l'app et retourne son URI en texte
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

// Crée le fichier temporaire dans lequel la caméra va écrire la photo
fun creerUriPhotoCamera(context: Context): Uri {
    val dossier = File(context.cacheDir, "photos").apply { mkdirs() }
    val fichier = File(dossier, "capture_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", fichier)
}