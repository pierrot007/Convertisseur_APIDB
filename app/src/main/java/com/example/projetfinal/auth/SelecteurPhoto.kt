package com.example.projetfinal.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Boîte de dialogue : galerie ou caméra. Renvoie le chemin de la photo copiée dans l'app.
@Composable
fun SelecteurPhoto(
    ouvert: Boolean,
    onFermer: () -> Unit,
    onPhotoChoisie: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // URI où la caméra écrit la photo (sauvegardé pour survivre à la rotation)
    var uriCamera by rememberSaveable { mutableStateOf<String?>(null) }

    fun traiter(uri: Uri) {
        scope.launch {
            val chemin = withContext(Dispatchers.IO) {
                copierPhotoDansAppli(context, uri, "photo_${System.currentTimeMillis()}.jpg")
            }
            chemin?.let(onPhotoChoisie)
        }
    }

    val galerie = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) traiter(uri) }

    val camera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { succes ->
        val uri = uriCamera
        if (succes && uri != null) traiter(Uri.parse(uri))
        uriCamera = null
    }

    if (ouvert) {
        AlertDialog(
            onDismissRequest = onFermer,
            title = { Text("Photo de profil") },
            text = {
                Column {
                    TextButton(onClick = {
                        onFermer()
                        galerie.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Text("Choisir dans la galerie")
                    }
                    TextButton(onClick = {
                        onFermer()
                        val uri = creerUriPhotoCamera(context)
                        uriCamera = uri.toString()
                        camera.launch(uri)
                    }) {
                        Text("Prendre une photo")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onFermer) {
                    Text("Annuler")
                }
            }
        )
    }
}