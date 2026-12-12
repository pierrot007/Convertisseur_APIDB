package com.example.projetfinal.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetfinal.donnees.Favori
import com.example.projetfinal.donnees.Role

@Composable
fun EcranFavoris(viewModel: AuthViewModel, onRetour: () -> Unit) {
    val utilisateur by viewModel.utilisateurConnecte.collectAsState()
    val mesFavoris by viewModel.mesFavoris.collectAsState()
    val favorisInviteur by viewModel.favorisInviteur.collectAsState()
    var erreur by remember { mutableStateOf<String?>(null) }
    var aSupprimer by remember { mutableStateOf<Favori?>(null) }

    val estInvite = utilisateur?.role == Role.INVITE
    val estUser = utilisateur?.role == Role.USER

    LaunchedEffect(estInvite) {
        if (estInvite) erreur = viewModel.chargerFavorisInviteur()
    }

    val fond = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black
    val liste = if (estInvite) favorisInviteur else mesFavoris
    val titre = if (estInvite) "Conversions de ${utilisateur?.nomInviteur}" else "Mes favoris"
    val sousTitre = if (estInvite) {
        "Lecture seule : un invité ne peut pas modifier ces conversions"
    } else {
        "Vos conversions enregistrées"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(fond.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.92f))
                )
            )
            .padding(20.dp)
    ) {
        // En-tête
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    titre,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    sousTitre,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFFFB300).copy(alpha = 0.25f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    "${liste.size}",
                    color = Color(0xFFFFD54F),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        erreur?.let {
            Text(it, color = Color(0xFFFF8A80))
            Spacer(Modifier.height(8.dp))
        }

        // Liste ou message vide
        if (liste.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Aucune conversion pour le moment",
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                    if (estUser) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Enregistrez une conversion depuis « Nouvelle conversion »",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(liste, key = { it.id }) { favori ->
                    FavoriCarte(
                        favori = favori,
                        peutSupprimer = estUser,
                        onSupprimer = { aSupprimer = favori }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(onClick = onRetour, modifier = Modifier.fillMaxWidth()) {
            Text("Retour")
        }
    }

    // Confirmation avant suppression
    aSupprimer?.let { favori ->
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer cette conversion ?") },
            text = { Text("Cette action est définitive.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.supprimerFavori(favori)
                    aSupprimer = null
                }) {
                    Text("Supprimer", color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { aSupprimer = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun FavoriCarte(
    favori: Favori,
    peutSupprimer: Boolean,
    onSupprimer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.05f)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                formaterDate(favori.dateCreation),
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
            if (peutSupprimer) {
                TextButton(onClick = onSupprimer) {
                    Text("Supprimer", fontSize = 12.sp, color = Color(0xFFFF8A80))
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            "${"%.2f".format(favori.montantSource)} ${favori.deviseSource}",
            fontSize = 18.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
        Text(
            "= ${"%.2f".format(favori.montantCible)} ${favori.deviseCible}",
            fontSize = 26.sp,
            color = Color(0xFFFFD54F),
            fontWeight = FontWeight.Bold
        )
    }
}