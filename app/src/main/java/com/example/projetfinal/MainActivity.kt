package com.example.projetfinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projetfinal.ui.theme.ProjetfinalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjetfinalTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "accueil"
    ) {
        // Écran 1 : Sélection de la devise
        composable("accueil") {
            MonEcranPrincipal(navController = navController)
        }

        // Écran 2 : Écran de conversion (reçoit le code et le taux)
        composable(
            route = "ecran_conversion/{codeDevise}/{tauxEnCad}",
            arguments = listOf(
                navArgument("codeDevise") { type = NavType.StringType },
                navArgument("tauxEnCad") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            val code = backStackEntry.arguments?.getString("codeDevise") ?: "USD"
            val taux = backStackEntry.arguments?.getFloat("tauxEnCad")?.toDouble() ?: 1.0

            EcranConversionExemple(
                codeDevise = code,
                tauxEnCad = taux,
                onRetour = { navController.popBackStack() }
            )
        }
    }
}
