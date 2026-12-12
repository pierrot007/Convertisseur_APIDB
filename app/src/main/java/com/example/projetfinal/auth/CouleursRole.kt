package com.example.projetfinal.auth

import androidx.compose.ui.graphics.Color
import com.example.projetfinal.donnees.Role

fun couleurPourRole(role: Role): Color = when (role) {
    Role.USER -> Color(0xFF0D47A1)   // bleu
    Role.INVITE -> Color(0xFF2E7D32) // vert
}