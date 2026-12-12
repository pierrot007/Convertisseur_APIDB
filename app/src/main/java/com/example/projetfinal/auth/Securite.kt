package com.example.projetfinal.auth

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

object Securite {
    fun nouveauSel(): String {
        val octets = ByteArray(16)
        SecureRandom().nextBytes(octets)
        return Base64.encodeToString(octets, Base64.NO_WRAP)
    }

    fun hacher(motDePasse: String, sel: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(Base64.decode(sel, Base64.NO_WRAP))
        val hash = digest.digest(motDePasse.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }
}