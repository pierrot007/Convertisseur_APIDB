package com.example.projetfinal.auth

import com.example.projetfinal.donnees.Favori
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val formatDateHeure: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault())

fun formaterDate(ms: Long): String = formatDateHeure.format(Instant.ofEpochMilli(ms))

fun resumeFavori(f: Favori): String =
    "${formaterDate(f.dateCreation)}\n" +
            "${"%.2f".format(f.montantSource)} ${f.deviseSource} = " +
            "${"%.2f".format(f.montantCible)} ${f.deviseCible}"