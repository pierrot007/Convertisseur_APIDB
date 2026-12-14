package com.example.projetfinal.conversion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetfinal.CacheDevises
import com.example.projetfinal.DeviseInfo
import com.example.projetfinal.auth.AuthViewModel
import com.example.projetfinal.auth.couleurPourRole

@Composable
fun EcranChoixConversion(
    viewModel: AuthViewModel,
    onContinuer: (String, String) -> Unit,
    onRetour: () -> Unit
) {
    val utilisateur by viewModel.utilisateurConnecte.collectAsState()
    val fond = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black

    var devises by remember { mutableStateOf<List<DeviseInfo>>(emptyList()) }
    var chargement by remember { mutableStateOf(true) }
    var erreur by remember { mutableStateOf<String?>(null) }

    // On sauvegarde les codes (String), pas les objets : ils survivent à la rotation
    var codeSource by rememberSaveable { mutableStateOf<String?>(null) }
    var codeCible by rememberSaveable { mutableStateOf<String?>(null) }

    val source = devises.find { it.code == codeSource }
    val cible = devises.find { it.code == codeCible }

    LaunchedEffect(Unit) {
        try {
            devises = CacheDevises.obtenir()
        } catch (e: Exception) {
            erreur = "Erreur : ${e.localizedMessage}"
        }
        chargement = false
    }

    val memeDevise = codeSource != null && codeSource == codeCible

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fond.copy(alpha = 0.85f))
            .padding(20.dp)
    ) {
        Text("Conversion", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(8.dp))

        when {
            chargement -> Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFFB300))
            }

            erreur != null -> Text(erreur!!, color = Color(0xFFFF8A80))

            else -> {
                SectionDevise(
                    titre = "Je détiens quelle devise ?",
                    devises = devises,
                    selection = source,
                    onChoix = { codeSource = it.code },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.height(12.dp))
                SectionDevise(
                    titre = "Je souhaite recevoir quelle devise ?",
                    devises = devises,
                    selection = cible,
                    onChoix = { codeCible = it.code },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (memeDevise) {
            Text("Choisissez deux devises différentes", fontSize = 12.sp, color = Color(0xFFFFD54F))
            Spacer(Modifier.height(6.dp))
        }

        Button(
            onClick = {
                val s = codeSource
                val c = codeCible
                if (s != null && c != null) onContinuer(s, c)
            },
            enabled = codeSource != null && codeCible != null && !memeDevise,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Continuer")
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onRetour, modifier = Modifier.fillMaxWidth()) {
            Text("Retour")
        }
    }
}

@Composable
private fun SectionDevise(
    titre: String,
    devises: List<DeviseInfo>,
    selection: DeviseInfo?,
    onChoix: (DeviseInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(titre, color = Color.White, fontWeight = FontWeight.Bold)
        selection?.let {
            Text("Sélection : ${it.drapeau} ${it.code}", fontSize = 12.sp, color = Color(0xFFFFD54F))
        }
        Spacer(Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(devises) { d ->
                val estChoisie = d.code == selection?.code
                Text(
                    text = "${d.drapeau}  ${d.code} - ${d.nom}",
                    color = if (estChoisie) Color(0xFFFFD54F) else Color.White,
                    fontWeight = if (estChoisie) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (estChoisie) Color(0xFFFFB300).copy(alpha = 0.25f)
                            else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onChoix(d) }
                        .padding(12.dp)
                )
            }
        }
    }
}