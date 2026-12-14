package com.example.projetfinal.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.projetfinal.MonEcranPrincipal
import com.example.projetfinal.auth.AuthViewModel
import com.example.projetfinal.auth.EcranAuth
import com.example.projetfinal.auth.EcranCompte
import com.example.projetfinal.auth.EcranFavoris
import com.example.projetfinal.auth.couleurPourRole
import com.example.projetfinal.conversion.EcranChoixConversion
import com.example.projetfinal.conversion.EcranMontant

fun NavGraphBuilder.grapheAppli(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    composable("connexion") {
        EcranAuth(viewModel = authViewModel) {
            navController.navigate("accueil") {
                popUpTo("connexion") { inclusive = true }
            }
        }
    }

    composable("accueil") {
        val utilisateur by authViewModel.utilisateurConnecte.collectAsState()
        MonEcranPrincipal(
            navController = navController,
            utilisateur = utilisateur,
            couleurRole = utilisateur?.role?.let(::couleurPourRole) ?: Color.Black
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