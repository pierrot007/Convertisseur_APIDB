package com.example.projetfinal.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetfinal.donnees.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AuthViewModel(
    application: Application,
    db: AppDatabase
) : AndroidViewModel(application) {

    // Constructeur utilisé par l'application (viewModel() a besoin de celui-ci)
    constructor(application: Application) : this(application, AppDatabase.obtenir(application))

    private val utilisateurDao = db.utilisateurDao()
    private val favoriDao = db.favoriDao()

    private val _utilisateurConnecte = MutableStateFlow<Utilisateur?>(null)
    val utilisateurConnecte: StateFlow<Utilisateur?> = _utilisateurConnecte

    // Favoris de l'utilisateur connecté
    @OptIn(ExperimentalCoroutinesApi::class)
    val mesFavoris: StateFlow<List<Favori>> = _utilisateurConnecte
        .flatMapLatest { u ->
            if (u == null) flowOf(emptyList<Favori>())
            else favoriDao.favorisDe(u.id)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Favoris de l'utilisateur qui a invité l'invité connecté
    private val _favorisInviteur = MutableStateFlow<List<Favori>>(emptyList())
    val favorisInviteur: StateFlow<List<Favori>> = _favorisInviteur

    // Retourne null si ça réussit, sinon le message d'erreur
    suspend fun inscrire(
        nom: String,
        motDePasse: String,
        photoUri: String?,
        role: Role,
        nomInviteur: String?
    ): String? {
        if (nom.isBlank() || motDePasse.isBlank()) return "Champs obligatoires"
        if (utilisateurDao.parNom(nom) != null) return "Ce nom d'utilisateur existe déjà"

        if (role == Role.INVITE) {
            if (nomInviteur.isNullOrBlank()) return "Indiquez le nom de l'utilisateur qui vous invite"
            val hote = utilisateurDao.parNom(nomInviteur.trim())
                ?: return "Utilisateur invitant introuvable"
            if (hote.role != Role.USER) return "Cet utilisateur ne peut pas en inviter d'autres"
        }

        val sel = Securite.nouveauSel()
        val id = utilisateurDao.inserer(
            Utilisateur(
                nomUtilisateur = nom,
                motDePasseHash = Securite.hacher(motDePasse, sel),
                sel = sel,
                photoUri = photoUri,
                role = role,
                nomInviteur = if (role == Role.INVITE) nomInviteur?.trim() else null
            )
        )
        _utilisateurConnecte.value = utilisateurDao.parId(id)
        return null
    }

    suspend fun connecter(nom: String, motDePasse: String): String? {
        val utilisateur = utilisateurDao.parNom(nom) ?: return "Utilisateur introuvable"
        if (Securite.hacher(motDePasse, utilisateur.sel) != utilisateur.motDePasseHash) {
            return "Mot de passe incorrect"
        }
        _utilisateurConnecte.value = utilisateur
        return null
    }

    fun deconnecter() {
        _utilisateurConnecte.value = null
        _favorisInviteur.value = emptyList()
    }


    // Retourne null si ça réussit, sinon le message d'erreur
    suspend fun modifierCompte(
        nouveauNom: String,
        nouveauMotDePasse: String?,
        nouvellePhoto: String?
    ): String? {
        val actuel = _utilisateurConnecte.value ?: return "Non connecté"
        val nom = nouveauNom.trim()
        if (nom.isBlank()) return "Le nom d'utilisateur est obligatoire"

        if (nom != actuel.nomUtilisateur && utilisateurDao.parNom(nom) != null) {
            return "Ce nom d'utilisateur existe déjà"
        }

        val hash: String
        val sel: String
        if (nouveauMotDePasse.isNullOrEmpty()) {
            // Mot de passe inchangé
            hash = actuel.motDePasseHash
            sel = actuel.sel
        } else {
            // Nouveau mot de passe : nouveau sel et nouveau hash
            sel = Securite.nouveauSel()
            hash = Securite.hacher(nouveauMotDePasse, sel)
        }

        utilisateurDao.modifier(
            actuel.copy(
                nomUtilisateur = nom,
                motDePasseHash = hash,
                sel = sel,
                photoUri = nouvellePhoto ?: actuel.photoUri
            )
        )
        _utilisateurConnecte.value = utilisateurDao.parId(actuel.id)
        return null
    }


    // Un invité ne peut jamais enregistrer de favori
    fun ajouterFavori(
        deviseSource: String,
        montantSource: Double,
        deviseCible: String,
        montantCible: Double
    ) {
        val u = _utilisateurConnecte.value ?: return
        if (u.role != Role.USER) return
        viewModelScope.launch {
            favoriDao.ajouter(
                Favori(
                    userId = u.id,
                    deviseSource = deviseSource,
                    montantSource = montantSource,
                    deviseCible = deviseCible,
                    montantCible = montantCible
                )
            )
        }
    }


    // Seul un utilisateur peut supprimer ses propres favoris
    fun supprimerFavori(favori: Favori) {
        val u = _utilisateurConnecte.value ?: return
        if (u.role != Role.USER || favori.userId != u.id) return
        viewModelScope.launch {
            favoriDao.supprimer(favori)
        }
    }

    // Charge les conversions de l'utilisateur qui a invité l'invité connecté
    suspend fun chargerFavorisInviteur(): String? {
        val u = _utilisateurConnecte.value ?: return "Non connecté"
        val nomHote = u.nomInviteur ?: return "Aucun utilisateur associé"
        val hote = utilisateurDao.parNom(nomHote) ?: return "Utilisateur introuvable"
        _favorisInviteur.value = favoriDao.favorisListe(hote.id)
        return null
    }
}