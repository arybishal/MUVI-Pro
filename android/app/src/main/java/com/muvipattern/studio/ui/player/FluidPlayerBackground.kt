package com.muvipattern.studio.ui.player

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.muvipattern.studio.ui.library.rememberArtworkColor
import kotlin.math.cos
import kotlin.math.sin

/**
 * LastWave-Native style fluid artwork background:
 * blurred rotating/drifting artwork layer + multi-radial artwork-derived ambient glows + contrast scrim.
 */
@Composable
internal fun FluidPlayerBackground(
    art: Any?,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    light: Boolean,
    modifier: Modifier = Modifier,
) {
    val fallback = if (light) MaterialTheme.colorScheme.surface else Color(0xFF141122)
    val seedColor = rememberArtworkColor(art, fallback)
    val ambientColor by animateColorAsState(seedColor, tween(700), label = "ambientColor")
    val ambientCompanion = rememberArtworkColor(art, MaterialTheme.colorScheme.secondary)
    val ambientDeep = rememberArtworkColor(art, MaterialTheme.colorScheme.tertiary)

    val drift = if (!reducedMotion && isPlaying) {
        val transition = rememberInfiniteTransition(label = "fluidDrift")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(28_000, easing = LinearEasing), RepeatMode.Restart),
            label = "fluidAngle",
        )
        angle
    } else {
        0f
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(fallback)) {
        val w = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val h = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val maxDim = maxOf(w, h)
        val rad = Math.toRadians(drift.toDouble())
        val dx = (cos(rad) * 0.08).toFloat()
        val dy = (sin(rad) * 0.06).toFloat()

        if (art != null) {
            AsyncImage(
                model = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.45f
                        scaleY = 1.45f
                        rotationZ = drift * 0.25f
                        alpha = if (light) 0.36f else 0.72f
                    }
                    .then(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(42.dp) else Modifier),
            )
        }

        // Theme-aware darkening/lifting base scrim
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    if (light) Color.White.copy(alpha = 0.56f) else Color.Black.copy(alpha = 0.48f),
                ),
        )

        // Multi-radial ambient artwork glows (LastWave-Native palette wash)
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0f to ambientColor.copy(alpha = if (light) 0.36f else 0.54f),
                        0.48f to ambientColor.copy(alpha = if (light) 0.14f else 0.22f),
                        1f to Color.Transparent,
                        center = Offset(w * (0.25f + dx), h * (0.20f + dy)),
                        radius = maxDim * 0.85f,
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0f to ambientCompanion.copy(alpha = if (light) 0.28f else 0.44f),
                        0.52f to ambientCompanion.copy(alpha = if (light) 0.10f else 0.18f),
                        1f to Color.Transparent,
                        center = Offset(w * (0.85f - dx), h * (0.65f - dy)),
                        radius = maxDim * 0.78f,
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0f to ambientDeep.copy(alpha = if (light) 0.20f else 0.34f),
                        0.55f to ambientDeep.copy(alpha = 0.10f),
                        1f to Color.Transparent,
                        center = Offset(w * (0.18f + dy), h * (0.84f - dx)),
                        radius = maxDim * 0.70f,
                    ),
                ),
        )

        // Bottom contrast gradient so transport & seekbar always stay legible
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.52f to Color.Transparent,
                        1f to (if (light) MaterialTheme.colorScheme.surface.copy(alpha = 0.48f) else Color.Black.copy(alpha = 0.54f)),
                    ),
                ),
        )
    }
}
