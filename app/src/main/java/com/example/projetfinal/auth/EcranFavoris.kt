package com.example.projetfinal.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetfinal.donnees.Role

@Composable
fun EcranFavoris(viewModel: AuthViewModel, onRetour: () -> Unit) {
    val utilisateur by viewModel.utilisateurConnecte.collectAsState()
    val mesFavoris by viewModel.mesFavoris.collectAsState()
    val favorisInviteur by viewModel.favorisInviteur.collectAsState()
    var erreur by remember { mutableStateOf<String?>(null) }

    val estInvite = utilisateur?.role == Role.INVITE

    LaunchedEffect(estInvite) {
        if (estInvite) erreur = viewModel.chargerFavorisInviteur()
    }

    val fond = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black
    val liste = if (estInvite) favorisInviteur else mesFavoris
    val titre = if (estInvite) "Conversions de ${utilisateur?.nomInviteur}" else "Mes favoris"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fond.copy(alpha = 0.85f))
            .padding(24.dp)
    ) {
        Text(titre, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        if (estInvite) {
            Text(
                "Mode consultation : un invité ne peut pas enregistrer de favoris.",
                fontSize = 12.sp,
                color = Color(0xFFFFD54F)
            )
        }
        erreur?.let { Text(it, color = Color(0xFFFF8A80)) }
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(liste) { favori ->
                Text(
                    text = resumeFavori(favori),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetour, modifier = Modifier.fillMaxWidth()) {
            Text("Retour")
        }
    }
}