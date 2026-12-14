package com.example.projetfinal.auth

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.projetfinal.donnees.AppDatabase
import com.example.projetfinal.donnees.Role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthViewModelTest {

    private lateinit var db: AppDatabase
    private lateinit var vm: AuthViewModel
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        val app = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        vm = AuthViewModel(app, db)
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    // --- Inscription et connexion ---

    @Test
    fun inscription_utilisateur_connecteLeCompte() = runTest(dispatcher) {
        assertNull(vm.inscrire("alice", "secret", null, Role.USER, null))
        assertEquals("alice", vm.utilisateurConnecte.value?.nomUtilisateur)
        assertEquals(Role.USER, vm.utilisateurConnecte.value?.role)
    }

    @Test
    fun inscription_nomDejaPris_retourneErreur() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        assertEquals(
            "Ce nom d'utilisateur existe déjà",
            vm.inscrire("alice", "autre", null, Role.USER, null)
        )
    }

    @Test
    fun connexion_mauvaisMotDePasse_retourneErreur() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        vm.deconnecter()
        assertEquals("Mot de passe incorrect", vm.connecter("alice", "faux"))
        assertNull(vm.utilisateurConnecte.value)
    }

    @Test
    fun connexion_bonMotDePasse_connecteLUtilisateur() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        vm.deconnecter()
        assertNull(vm.connecter("alice", "secret"))
        assertEquals("alice", vm.utilisateurConnecte.value?.nomUtilisateur)
    }

    // --- Invités ---

    @Test
    fun invite_hoteInconnu_retourneErreur() = runTest(dispatcher) {
        assertEquals(
            "Utilisateur invitant introuvable",
            vm.inscrire("bob", "x", null, Role.INVITE, "inconnu")
        )
    }

    @Test
    fun invite_hoteQuiEstLuiMemeInvite_retourneErreur() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        vm.inscrire("bob", "x", null, Role.INVITE, "alice")
        vm.deconnecter()
        assertEquals(
            "Cet utilisateur ne peut pas en inviter d'autres",
            vm.inscrire("carl", "y", null, Role.INVITE, "bob")
        )
    }

    @Test
    fun invite_nePeutPasEnregistrerDeFavori() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        vm.deconnecter()
        vm.inscrire("bob", "x", null, Role.INVITE, "alice")
        val bobId = vm.utilisateurConnecte.value!!.id

        vm.ajouterFavori("USD", 10.0, "CAD", 13.5)
        advanceUntilIdle()

        assertTrue(db.favoriDao().favorisListe(bobId).isEmpty())
    }

    // --- Favoris ---

    @Test
    fun utilisateur_ajouteEtSupprimeUnFavori() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        val id = vm.utilisateurConnecte.value!!.id

        vm.ajouterFavori("USD", 10.0, "CAD", 13.5)
        advanceUntilIdle()
        val favoris = db.favoriDao().favorisListe(id)
        assertEquals(1, favoris.size)

        vm.supprimerFavori(favoris.first())
        advanceUntilIdle()
        assertTrue(db.favoriDao().favorisListe(id).isEmpty())
    }

    @Test
    fun utilisateur_neSupprimePasLesFavorisDunAutre() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        val aliceId = vm.utilisateurConnecte.value!!.id
        vm.ajouterFavori("USD", 10.0, "CAD", 13.5)
        advanceUntilIdle()
        val favoriAlice = db.favoriDao().favorisListe(aliceId).first()

        vm.deconnecter()
        vm.inscrire("bob", "x", null, Role.USER, null)
        vm.supprimerFavori(favoriAlice)
        advanceUntilIdle()

        assertEquals(1, db.favoriDao().favorisListe(aliceId).size)
    }

    // --- Modification du compte ---

    @Test
    fun modifierCompte_changeLeMotDePasse() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        assertNull(vm.modifierCompte("alice", "nouveau", null))

        vm.deconnecter()
        assertEquals("Mot de passe incorrect", vm.connecter("alice", "secret"))
        assertNull(vm.connecter("alice", "nouveau"))
    }

    @Test
    fun modifierCompte_nomDejaPris_retourneErreur() = runTest(dispatcher) {
        vm.inscrire("alice", "secret", null, Role.USER, null)
        vm.deconnecter()
        vm.inscrire("bob", "x", null, Role.USER, null)

        assertEquals(
            "Ce nom d'utilisateur existe déjà",
            vm.modifierCompte("alice", null, null)
        )
    }
}