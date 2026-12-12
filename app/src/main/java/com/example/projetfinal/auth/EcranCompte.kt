package com.example.projetfinal.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projetfinal.donnees.Role

@Composable
fun EcranCompte(
    viewModel: AuthViewModel,
    onDeconnexion: () -> Unit,
    onRetour: () -> Unit
) {
    val utilisateur by viewModel.utilisateurConnecte.collectAsState()
    val fond = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black
    val photo = utilisateur?.photoUri

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fond.copy(alpha = 0.85f))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Gestion du compte", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                AsyncImage(
                    model = photo,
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

        Spacer(Modifier.height(16.dp))
        Text(utilisateur?.nomUtilisateur ?: "", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            if (utilisateur?.role == Role.INVITE) "Compte invité" else "Compte utilisateur",
            color = Color.White.copy(alpha = 0.8f)
        )
        if (utilisateur?.role == Role.INVITE) {
            Text("Invité par : ${utilisateur?.nomInviteur}", color = Color.White.copy(alpha = 0.8f))
        }

        Spacer(Modifier.height(32.dp))
        Button(onClick = onDeconnexion, modifier = Modifier.fillMaxWidth()) {
            Text("Déconnexion")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onRetour, modifier = Modifier.fillMaxWidth()) {
            Text("Retour")
        }
    }
}