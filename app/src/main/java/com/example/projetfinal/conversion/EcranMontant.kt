package com.example.projetfinal.conversion

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetfinal.CacheDevises
import com.example.projetfinal.DeviseInfo
import com.example.projetfinal.auth.AuthViewModel
import com.example.projetfinal.auth.couleurPourRole
import com.example.projetfinal.auth.formaterDate
import com.example.projetfinal.donnees.Role
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun EcranMontant(
    viewModel: AuthViewModel,
    codeSource: String,
    codeCible: String,
    onRetour: () -> Unit
) {
    val context = LocalContext.current
    val utilisateur by viewModel.utilisateurConnecte.collectAsState()
    val fond = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black

    var source by remember { mutableStateOf<DeviseInfo?>(null) }
    var cible by remember { mutableStateOf<DeviseInfo?>(null) }
    var montant by rememberSaveable { mutableStateOf("") }
    var erreur by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(codeSource, codeCible) {
        try {
            val liste = CacheDevises.obtenir()
            source = liste.find { it.code == codeSource }
            cible = liste.find { it.code == codeCible }
        } catch (e: Exception) {
            erreur = "Erreur : ${e.localizedMessage}"
        }
    }

    val src = source
    val dst = cible
    val montantNum = montant.replace(',', '.').toDoubleOrNull()
    val resultat = if (src != null && dst != null && montantNum != null) {
        montantNum * src.tauxEnCad / dst.tauxEnCad
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fond.copy(alpha = 0.85f))
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Montant à convertir", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(8.dp))

        if (src != null && dst != null) {
            Text("${src.drapeau} ${src.code}  →  ${dst.drapeau} ${dst.code}", color = Color.White.copy(alpha = 0.9f))
        }
        erreur?.let { Text(it, color = Color(0xFFFF8A80)) }

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = montant,
            onValueChange = {
                montant = it
                message = null
            },
            label = { Text("Montant en $codeSource") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        if (src != null && dst != null && montantNum != null && resultat != null) {
            Text(
                "${"%.2f".format(resultat)} ${dst.code}",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD54F)
            )
            Text(
                "Taux : 1 ${src.code} = ${"%.4f".format(src.tauxEnCad / dst.tauxEnCad)} ${dst.code}",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(Modifier.height(20.dp))

            if (utilisateur?.role == Role.USER) {
                Button(
                    onClick = {
                        viewModel.ajouterFavori(src.code, montantNum, dst.code, resultat)
                        message = "Conversion enregistrée en favori"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enregistrer en favori")
                }
            } else {
                Text(
                    "Les invités ne peuvent pas enregistrer de favoris.",
                    fontSize = 12.sp,
                    color = Color(0xFFFFD54F)
                )
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    val texte = "${formaterDate(System.currentTimeMillis())} : " +
                            "${"%.2f".format(montantNum)} ${src.code} = " +
                            "${"%.2f".format(resultat)} ${dst.code}"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, texte)
                    }
                    context.startActivity(Intent.createChooser(intent, "Partager la conversion"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Partager")
            }
        }

        message?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = Color(0xFF81C784))
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(onClick = onRetour, modifier = Modifier.fillMaxWidth()) {
            Text("Retour")
        }
    }
}