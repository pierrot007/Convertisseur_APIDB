package com.example.projetfinal

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

// Liste de vos ressources de billets
val listeBillets = listOf(
    R.drawable.aud,
    R.drawable.bwa,
    R.drawable.cad,
    R.drawable.chf,
    R.drawable.egp,
    R.drawable.euro,
    R.drawable.gbp,
    R.drawable.inr,
    R.drawable.kwd,
    R.drawable.leu,
    R.drawable.mrd,
    R.drawable.mxp,
    R.drawable.nzd,
    R.drawable.rub,
    R.drawable.sar,
    R.drawable.trk,
    R.drawable.usd,
    R.drawable.vnd,
    R.drawable.yen,
    R.drawable.yuan
)

// Liste de couleurs aléatoires
val listeCouleurs = listOf(
    Color(0xFF45EF4E), Color(0xFF418DE5), Color(0xFFDA4747),
    Color(0xFFDE7A29), Color(0xFFB875EF), Color(0xFF21C9D9)
)

@Composable
fun FondDallesAnimees(
    modifier: Modifier = Modifier,
    colonnes: Int = 2,
    lignes: Int = 8
) {
    // Le conteneur principal applique le flou sur l'ensemble du fond
    Box(
        modifier = modifier
            .fillMaxSize()
            .blur(radius = 4.dp) // <-- C'est ici que le flou est appliqué (Android 12+)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(lignes) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(colonnes) {
                        DalleRotative(modifier = Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

@Composable
fun DalleRotative(modifier: Modifier = Modifier) {
    // État de retournement (false = couleur, true = billet)
    var estRetourne by remember { mutableStateOf(Random.nextBoolean()) }

    // Sélection aléatoire initiale
    var couleurActuelle by remember { mutableStateOf(listeCouleurs.random()) }
    var billetActuel by remember { mutableStateOf(listeBillets.random()) }

    // Animation fluide de 0° à 180°
    val rotation by animateFloatAsState(
        targetValue = if (estRetourne) 180f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "rotationY"
    )

    // Boucle infinie avec un délai aléatoire pour désynchroniser les dalles
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2000, 6000)) // Attend entre 2 et 6 secondes
            estRetourne = !estRetourne

            // On attend la moitié de l'animation (90°) pour changer le contenu caché
            delay(400)
            if (estRetourne) {
                couleurActuelle = listeCouleurs.random()
            } else {
                billetActuel = listeBillets.random()
            }
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density // Donne l'effet de perspective 3D
            }
            .clip(RoundedCornerShape(12.dp))
    ) {
        // Si la rotation dépasse 90°, on affiche le verso (le billet)
        if (rotation <= 90f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(couleurActuelle)
            )
        } else {
            Image(
                painter = painterResource(id = billetActuel),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    // On remet l'image à l'endroit car la rotation de 180° l'a inversée en miroir
                    .graphicsLayer { rotationY = 180f }
            )
        }
    }
}
