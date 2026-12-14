package com.example.projetfinal.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projetfinal.donnees.Role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EcranCompte(
    viewModel: AuthViewModel,
    onDeconnexion: () -> Unit,
    onRetour: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val utilisateur by viewModel.utilisateurConnecte.collectAsState()
    val fond = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black

    var nom by rememberSaveable { mutableStateOf(utilisateur?.nomUtilisateur ?: "") }
    var photoChoisie by rememberSaveable { mutableStateOf<String?>(null) }
    var nouveauMdp by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val choisirPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) photoChoisie = uri.toString() }

    // Le mot de passe n'est modifié que si l'un des deux champs est rempli
    val mdpModifie = nouveauMdp.isNotEmpty() || confirmation.isNotEmpty()
    val mdpInvalide = mdpModifie && nouveauMdp != confirmation
    val peutEnregistrer = nom.isNotBlank() && !mdpInvalide

    fun enregistrer() {
        scope.launch {
            erreur = null
            message = null

            val nouvellePhoto = photoChoisie?.let { texte ->
                withContext(Dispatchers.IO) {
                    copierPhotoDansAppli(context, Uri.parse(texte), "photo_${System.currentTimeMillis()}.jpg")
                }
            }

            val resultat = viewModel.modifierCompte(
                nouveauNom = nom,
                nouveauMotDePasse = if (nouveauMdp.isNotEmpty()) nouveauMdp else null,
                nouvellePhoto = nouvellePhoto
            )

            if (resultat != null) {
                erreur = resultat
            } else {
                message = "Modifications enregistrées"
                nouveauMdp = ""
                confirmation = ""
                photoChoisie = null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fond.copy(alpha = 0.85f))
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Gestion du compte", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(20.dp))

        // Photo : toucher pour la changer
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
                .clickable {
                    choisirPhoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            val affichee: Any? = photoChoisie ?: utilisateur?.photoUri
            if (affichee != null) {
                AsyncImage(
                    model = affichee,
                    contentDescription = "Photo de profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    utilisateur?.nomUtilisateur?.firstOrNull()?.uppercase() ?: "?",
                    fontSize = 40.sp,
                    color = Color.White
                )
            }
        }
        Text(
            "Touchez la photo pour la changer",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom d'utilisateur") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nouveauMdp,
            onValueChange = { nouveauMdp = it },
            label = { Text("Nouveau mot de passe") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            supportingText = { Text("Laisser vide pour ne pas changer") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = confirmation,
            onValueChange = { confirmation = it },
            label = { Text("Confirmer le mot de passe") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = mdpInvalide,
            supportingText = {
                when {
                    mdpInvalide -> Text(
                        "Les deux mots de passe ne sont pas identiques",
                        color = Color(0xFFFF8A80)
                    )
                    mdpModifie -> Text(
                        "Les mots de passe sont identiques",
                        color = Color(0xFF81C784)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        erreur?.let { Text(it, color = Color(0xFFFF8A80)) }
        message?.let { Text(it, color = Color(0xFF81C784)) }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { enregistrer() },
            enabled = peutEnregistrer,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Enregistrer les modifications")
        }

        Spacer(Modifier.height(24.dp))

        Text(
            if (utilisateur?.role == Role.INVITE) "Compte invité" else "Compte utilisateur",
            color = Color.White.copy(alpha = 0.8f)
        )
        if (utilisateur?.role == Role.INVITE) {
            Text("Invité par : ${utilisateur?.nomInviteur}", color = Color.White.copy(alpha = 0.8f))
        }

        Spacer(Modifier.height(24.dp))

        Button(onClick = onDeconnexion, modifier = Modifier.fillMaxWidth()) {
            Text("Déconnexion")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onRetour, modifier = Modifier.fillMaxWidth()) {
            Text("Retour")
        }
    }
}