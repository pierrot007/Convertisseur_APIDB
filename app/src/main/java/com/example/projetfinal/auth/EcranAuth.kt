package com.example.projetfinal.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projetfinal.donnees.Role
import kotlinx.coroutines.launch

@Composable
fun EcranAuth(viewModel: AuthViewModel, onSucces: () -> Unit) {
    // Ces valeurs survivent à la rotation de l'écran
    var inscription by rememberSaveable { mutableStateOf(false) }
    var nom by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf(Role.USER) }
    var nomInviteur by rememberSaveable { mutableStateOf("") }
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }

    // Le mot de passe n'est pas sauvegardé (il ne doit pas être stocké dans le Bundle système)
    var motDePasse by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    val choisirPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> photoUri = uri?.toString() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B1B1F))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (inscription) "Créer un compte" else "Connexion",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(16.dp))

            // Photo de profil (inscription seulement)
            if (inscription) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable {
                            choisirPhoto.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Photo de profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("Photo", color = Color.White)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it },
                label = { Text("Nom d'utilisateur") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            // Type de compte (inscription seulement)
            if (inscription) {
                Text("Type de compte", color = Color.White)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = role == Role.USER, onClick = { role = Role.USER })
                    Text("Utilisateur", color = Color.White)
                    Spacer(Modifier.width(16.dp))
                    RadioButton(selected = role == Role.INVITE, onClick = { role = Role.INVITE })
                    Text("Invité", color = Color.White)
                }
                if (role == Role.INVITE) {
                    OutlinedTextField(
                        value = nomInviteur,
                        onValueChange = { nomInviteur = it },
                        label = { Text("Nom de l'utilisateur qui vous invite") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = motDePasse,
                onValueChange = { motDePasse = it },
                label = { Text("Mot de passe") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            erreur?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFFFF8A80))
            }
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {
                        erreur = if (inscription) {
                            viewModel.inscrire(nom.trim(), motDePasse, photoUri, role, nomInviteur)
                        } else {
                            viewModel.connecter(nom.trim(), motDePasse)
                        }
                        if (erreur == null) onSucces()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (inscription) "S'inscrire" else "Se connecter")
            }

            TextButton(onClick = { inscription = !inscription; erreur = null }) {
                Text(
                    if (inscription) "J'ai déjà un compte" else "Créer un compte",
                    color = Color.White
                )
            }
        }
    }
}