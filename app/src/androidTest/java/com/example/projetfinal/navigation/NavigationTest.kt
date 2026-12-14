package com.example.projetfinal.navigation

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.projetfinal.auth.AuthViewModel
import com.example.projetfinal.donnees.AppDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var vm: AuthViewModel
    private var navController: NavHostController? = null

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        vm = AuthViewModel(app, db)

        composeRule.setContent {
            val nav = rememberNavController()
            navController = nav
            NavHost(navController = nav, startDestination = "connexion") {
                grapheAppli(nav, vm)
            }
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // Route actuellement affichée (ex. "accueil", "compte")
    private fun routeActuelle(): String? =
        navController?.currentBackStackEntry?.destination?.route

    private fun attendreRoute(route: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            routeActuelle() == route
        }
    }

    // Crée un compte via l'interface, puis attend l'arrivée sur l'accueil
    private fun inscrireEtAttendreAccueil(nom: String) {
        composeRule.onNodeWithText("Créer un compte").performClick()
        composeRule.onNodeWithText("Nom d'utilisateur").performTextInput(nom)
        composeRule.onNodeWithText("Mot de passe").performTextInput("secret")
        composeRule.onNodeWithText("S'inscrire").performClick()
        attendreRoute("accueil")
    }

    @Test
    fun inscription_meneALAccueil() {
        inscrireEtAttendreAccueil("alice")
        assertEquals("accueil", routeActuelle())
    }

    @Test
    fun accueil_nouvelleConversion_ouvreChoixDevises() {
        inscrireEtAttendreAccueil("alice")
        composeRule.onNodeWithText("Nouvelle conversion").performClick()
        attendreRoute("choix_devises")
    }

    @Test
    fun accueil_mesFavoris_ouvreFavoris() {
        inscrireEtAttendreAccueil("alice")
        composeRule.onNodeWithText("Mes favoris").performClick()
        attendreRoute("favoris")
    }

    @Test
    fun accueil_gestionDuCompte_puisDeconnexion_revientAConnexion() {
        inscrireEtAttendreAccueil("alice")
        composeRule.onNodeWithText("Gestion du compte").performClick()
        attendreRoute("compte")
        composeRule.onNodeWithText("Déconnexion").performClick()
        attendreRoute("connexion")
    }
}