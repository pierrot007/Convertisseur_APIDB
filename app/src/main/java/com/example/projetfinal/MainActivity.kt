package com.example.projetfinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projetfinal.auth.AuthViewModel
import com.example.projetfinal.auth.EcranAuth
import com.example.projetfinal.auth.EcranCompte
import com.example.projetfinal.auth.EcranFavoris
import com.example.projetfinal.auth.couleurPourRole
import com.example.projetfinal.conversion.EcranChoixConversion
import com.example.projetfinal.conversion.EcranMontant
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
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    val navController = rememberNavController()
    val utilisateur by authViewModel.utilisateurConnecte.collectAsState()
    val couleur = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black

    NavHost(
        navController = navController,
        startDestination = "connexion"
    ) {
        composable("connexion") {
            EcranAuth(viewModel = authViewModel) {
                navController.navigate("accueil") {
                    popUpTo("connexion") { inclusive = true }
                }
            }
        }

        composable("accueil") {
            MonEcranPrincipal(
                navController = navController,
                utilisateur = utilisateur,
                couleurRole = couleur
            )
        }

        composable("favoris") {
            EcranFavoris(viewModel = authViewModel) {
                navController.popBackStack()
            }
        }

        composable("compte") {
            EcranCompte(
                viewModel = authViewModel,
                onDeconnexion = {
                    authViewModel.deconnecter()
                    navController.navigate("connexion") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onRetour = { navController.popBackStack() }
            )
        }

        composable("choix_devises") {
            EcranChoixConversion(
                viewModel = authViewModel,
                onContinuer = { source, cible ->
                    navController.navigate("montant/$source/$cible")
                },
                onRetour = { navController.popBackStack() }
            )
        }

        composable(
            route = "montant/{source}/{cible}",
            arguments = listOf(
                navArgument("source") { type = NavType.StringType },
                navArgument("cible") { type = NavType.StringType }
            )
        ) { entry ->
            EcranMontant(
                viewModel = authViewModel,
                codeSource = entry.arguments?.getString("source") ?: "CAD",
                codeCible = entry.arguments?.getString("cible") ?: "USD",
                onRetour = { navController.popBackStack() }
            )
        }
    }
}