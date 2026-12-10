package com.example.projetfinal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DeviseInfo(
    val code: String,
    val nom: String,
    val drapeau: String,
    val tauxEnCad: Double
)

// 2. Composant visuel pour chaque ligne du tableau
@Composable
fun LigneDevise(
    devise: DeviseInfo,
    estSelectionne: Boolean,
    onClick: () -> Unit
) {
    val couleurFond = if (estSelectionne) {
        Color(0xFFFFB300).copy(alpha = 0.25f)
    } else {
        Color.White.copy(alpha = 0.05f)
    }

    val bordure = if (estSelectionne) {
        androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFFFB300))
    } else {
        androidx.compose.foundation.BorderStroke(1.dp, Color.Transparent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(couleurFond)
            .border(bordure, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = devise.drapeau, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = devise.code,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = devise.nom,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }

        Text(
            text = String.format("%.4f $ CAD", devise.tauxEnCad),
            color = if (estSelectionne) Color(0xFFFFD54F) else Color.White,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp
        )
    }
}