package com.example.projetfinal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.Locale

@Composable
fun EcranConversionExemple(codeDevise: String, tauxEnCad: Double, onRetour: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Conversion : 1 $codeDevise = ${String.format("%.4f", tauxEnCad)} CAD",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onRetour) {
            Text("Changer de devise")
        }
    }
}

@Composable
fun MonEcranPrincipal(navController: NavController) {
    var deviseSelectionnee by remember { mutableStateOf<DeviseInfo?>(null) }

    // États pour l'API
    var listeDevises by remember { mutableStateOf<List<DeviseInfo>>(emptyList()) }
    var enChargement by remember { mutableStateOf(true) }
    var messageErreur by remember { mutableStateOf<String?>(null) }

    // Appel réseau au démarrage de l'écran
    LaunchedEffect(Unit) {
        try {
            val reponseListe = RetrofitClient.api.getTauxDepuisCad("CAD")

            listeDevises = reponseListe.mapNotNull { item ->
                val codeMaj = item.quote.uppercase(Locale.ROOT)
                if (codeMaj != "CAD" && item.rate > 0 && estUneVraieDevisePays(codeMaj)) {
                    DeviseInfo(
                        code = codeMaj,
                        nom = obtenirNomDevise(codeMaj),
                        drapeau = obtenirDrapeauDevise(codeMaj),
                        tauxEnCad = 1.0 / item.rate
                    )
                } else null
            }.sortedBy { it.code }

            enChargement = false
        } catch (e: Exception) {
            messageErreur = "Erreur : ${e.localizedMessage}"
            enChargement = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FondDallesAnimees()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Francdroid",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 6.sp
            )
            Text(
                text = "Bureau de change",
                color = Color(0xFFFFD54F),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Choisissez une devise pour commencer",
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Conteneur du tableau avec gestion du chargement et des erreurs
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    enChargement -> {
                        CircularProgressIndicator(color = Color(0xFFFFB300))
                    }
                    messageErreur != null -> {
                        Text(
                            text = messageErreur!!,
                            color = Color(0xFFFF8A80),
                            textAlign = TextAlign.Center
                        )
                    }
                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("DEVISE", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("VALEUR EN CAD", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(top = 8.dp)
                            ) {
                                items(listeDevises) { devise ->
                                    LigneDevise(
                                        devise = devise,
                                        estSelectionne = devise == deviseSelectionnee,
                                        onClick = { deviseSelectionnee = devise }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    deviseSelectionnee?.let { devise ->
                        // On passe le code ET le taux actuel dans l'URL de navigation
                        navController.navigate("ecran_conversion/${devise.code}/${devise.tauxEnCad}")
                    }
                },
                enabled = deviseSelectionnee != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFB300),
                    contentColor = Color.Black,
                    disabledContainerColor = Color.White.copy(alpha = 0.15f),
                    disabledContentColor = Color.White.copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = deviseSelectionnee?.let { "Continuer avec ${it.code}" } ?: "Sélectionnez une devise",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Francdroid a été fondée par Pierre-Ivan Dabo & Filip George Nicolau",
                fontSize = 10.sp,
                color = Color(0xFFFFD54F),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
