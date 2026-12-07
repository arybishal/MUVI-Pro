package com.muvipattern.studio.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

/** Sibling-owned backdrop for main shell / screen content. Never exposed to the captured subtree itself. */
val LocalBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** Sibling-owned backdrop for player artwork & scrims. */
val LocalPlayerBackdrop = staticCompositionLocalOf<Backdrop?> { null }

enum class LiquidGlassPreset {
    BottomNavigation,
    MiniPlayer,
    PlayerControls,
    FloatingControls,
    ModalSheet,
    ContextMenu,
    Overlay,
    Card,
}

@Immutable
internal data class GlassRecipe(
    val blurRadius: Dp,
    val saturation: Float,
    val refractionDivisor: Float,
    val lensHeight: Dp,
    val rimAlpha: Float?,
    val shadowRadius: Dp,
    val shadowAlpha: Float,
    val innerShadowRadius: Dp,
    val innerShadowAlpha: Float,
    val darkVeilAlpha: Float,
    val lightVeilAlpha: Float,
)

private object GlassRecipes {
    fun forPreset(preset: LiquidGlassPreset): GlassRecipe = when (preset) {
        LiquidGlassPreset.BottomNavigation -> GlassRecipe(
            blurRadius = 14.dp,
            saturation = 1.08f,
            refractionDivisor = 6f,
            lensHeight = 14.dp,
            rimAlpha = 0.28f,
            shadowRadius = 14.dp,
            shadowAlpha = 0.20f,
            innerShadowRadius = 4.dp,
            innerShadowAlpha = 0.08f,
            darkVeilAlpha = 0.36f,
            lightVeilAlpha = 0.46f,
        )
        LiquidGlassPreset.MiniPlayer -> GlassRecipe(
            blurRadius = 14.dp,
            saturation = 1.08f,
            refractionDivisor = 6f,
            lensHeight = 14.dp,
            rimAlpha = 0.28f,
            shadowRadius = 16.dp,
            shadowAlpha = 0.22f,
            innerShadowRadius = 4.dp,
            innerShadowAlpha = 0.08f,
            darkVeilAlpha = 0.38f,
            lightVeilAlpha = 0.48f,
        )
        LiquidGlassPreset.PlayerControls -> GlassRecipe(
            blurRadius = 10.dp,
            saturation = 1.08f,
            refractionDivisor = 6f,
            lensHeight = 16.dp,
            rimAlpha = 0.28f,
            shadowRadius = 12.dp,
            shadowAlpha = 0.20f,
            innerShadowRadius = 3.dp,
            innerShadowAlpha = 0.08f,
            darkVeilAlpha = 0.36f,
            lightVeilAlpha = 0.44f,
        )
        LiquidGlassPreset.FloatingControls -> GlassRecipe(
            blurRadius = 10.dp,
            saturation = 1.06f,
            refractionDivisor = 6f,
            lensHeight = 14.dp,
            rimAlpha = 0.30f,
            shadowRadius = 10.dp,
            shadowAlpha = 0.18f,
            innerShadowRadius = 2.dp,
            innerShadowAlpha = 0.06f,
            darkVeilAlpha = 0.40f,
            lightVeilAlpha = 0.48f,
        )
        LiquidGlassPreset.ModalSheet -> GlassRecipe(
            blurRadius = 14.dp,
            saturation = 1.06f,
            refractionDivisor = 6f,
            lensHeight = 13.dp,
            rimAlpha = null,
            shadowRadius = 20.dp,
            shadowAlpha = 0.26f,
            innerShadowRadius = 4.dp,
            innerShadowAlpha = 0.06f,
            darkVeilAlpha = 0.50f,
            lightVeilAlpha = 0.56f,
        )
        LiquidGlassPreset.ContextMenu -> GlassRecipe(
            blurRadius = 12.dp,
            saturation = 1.06f,
            refractionDivisor = 6f,
            lensHeight = 13.dp,
            rimAlpha = null,
            shadowRadius = 16.dp,
            shadowAlpha = 0.24f,
            innerShadowRadius = 3.dp,
            innerShadowAlpha = 0.06f,
            darkVeilAlpha = 0.50f,
            lightVeilAlpha = 0.56f,
        )
        LiquidGlassPreset.Overlay -> GlassRecipe(
            blurRadius = 14.dp,
            saturation = 1.05f,
            refractionDivisor = 6f,
            lensHeight = 13.dp,
            rimAlpha = null,
            shadowRadius = 12.dp,
            shadowAlpha = 0.18f,
            innerShadowRadius = 2.dp,
            innerShadowAlpha = 0.05f,
            darkVeilAlpha = 0.48f,
            lightVeilAlpha = 0.54f,
        )
        LiquidGlassPreset.Card -> GlassRecipe(
            blurRadius = 10.dp,
            saturation = 1.06f,
            refractionDivisor = 6f,
            lensHeight = 13.dp,
            rimAlpha = 0.26f,
            shadowRadius = 10.dp,
            shadowAlpha = 0.16f,
            innerShadowRadius = 2.dp,
            innerShadowAlpha = 0.06f,
            darkVeilAlpha = 0.44f,
            lightVeilAlpha = 0.52f,
        )
    }
}

/** Theme-aware container tint for liquid glass chrome (capped so refracted backdrop shows through). */
@Composable
fun liquidGlassContainerColor(
    preset: LiquidGlassPreset = LiquidGlassPreset.Card,
    isDark: Boolean = isSystemInDarkTheme(),
    tint: Color = MaterialTheme.colorScheme.surfaceContainer,
): Color {
    val recipe = GlassRecipes.forPreset(preset)
    val alpha = if (isDark) recipe.darkVeilAlpha else recipe.lightVeilAlpha
    return tint.copy(alpha = alpha)
}

/**
 * Shared Kyant0 Backdrop 2.0.1 liquid-glass chrome modifier.
 * - API 33+: colorControls, Gaussian blur, and SDF lens refraction on CornerBasedShapes (chromaticAberration = false).
 * - API 31-32: colorControls and hardware blur (lens omitted).
 * - API < 31 / Preview / missing backdrop: restrained theme-keyed translucent fallback without fake white strokes.
 */
@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape = RoundedCornerShape(16.dp),
    preset: LiquidGlassPreset = LiquidGlassPreset.Card,
    backdrop: Backdrop? = LocalBackdrop.current,
    tint: Color = MaterialTheme.colorScheme.surfaceContainer,
    isDark: Boolean = isSystemInDarkTheme(),
    enabled: Boolean = true,
): Modifier {
    val inspection = LocalInspectionMode.current
    val glassEnabled = enabled && LocalLiquidGlass.current
    val recipe = remember(preset) { GlassRecipes.forPreset(preset) }
    val veilColor = remember(tint, isDark, recipe, glassEnabled) {
        val alpha = if (glassEnabled) {
            if (isDark) recipe.darkVeilAlpha else recipe.lightVeilAlpha
        } else {
            if (isDark) 0.92f else 0.94f
        }
        tint.copy(alpha = alpha)
    }

    if (!glassEnabled || inspection || backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this.canvasLiquidGlassChrome(shape = shape, veilColor = veilColor, isDark = isDark)
    }

    val highlight = remember(recipe.rimAlpha) {
        recipe.rimAlpha?.let { alpha ->
            Highlight(
                width = 0.5.dp,
                style = HighlightStyle.Plain(color = Color.White.copy(alpha = alpha)),
            )
        }
    }
    val shadow = remember(recipe.shadowRadius, recipe.shadowAlpha) {
        Shadow(
            radius = recipe.shadowRadius,
            color = Color.Black.copy(alpha = recipe.shadowAlpha),
        )
    }
    val innerShadow = remember(recipe.innerShadowRadius, recipe.innerShadowAlpha) {
        InnerShadow(
            radius = recipe.innerShadowRadius,
            color = Color.Black.copy(alpha = recipe.innerShadowAlpha),
        )
    }
    val canLens = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shape is CornerBasedShape

    return this
        .clip(shape)
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                if (size.isSpecified && size.width > 0f && size.height > 0f) {
                    colorControls(saturation = recipe.saturation)
                    blur(recipe.blurRadius.toPx())
                    if (canLens) {
                        val maxRefraction = (size.minDimension / recipe.refractionDivisor).coerceAtLeast(0f)
                        val heightPx = recipe.lensHeight.toPx().coerceAtMost(size.minDimension * 0.45f)
                        if (maxRefraction > 0.5f && heightPx > 0.5f) {
                            lens(
                                refractionHeight = heightPx,
                                refractionAmount = maxRefraction,
                                depthEffect = true,
                                chromaticAberration = false,
                            )
                        }
                    }
                }
            },
            highlight = { highlight },
            shadow = { shadow },
            innerShadow = { innerShadow },
            onDrawSurface = {
                drawRect(veilColor)
            },
        )
}

/**
 * Subtle ambient background wash for the background-only sibling layer (`bgBackdrop`).
 * Gives cards, panes, and floating pills gentle optical depth and color variation to refract
 * while preserving text legibility and light/dark contrast.
 */
@Composable
fun Modifier.ambientGlassBackground(): Modifier {
    val bg = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val isDark = Studio.colors.dark
    val glassEnabled = LocalLiquidGlass.current
    if (!glassEnabled) return this.background(bg)
    return this
        .background(bg)
        .drawWithCache {
            val topGlow = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = if (isDark) 0.14f else 0.08f),
                    Color.Transparent,
                ),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 0.12f),
                radius = (size.maxDimension * 0.65f).coerceAtLeast(1f),
            )
            val bottomGlow = Brush.radialGradient(
                colors = listOf(
                    tertiary.copy(alpha = if (isDark) 0.10f else 0.06f),
                    Color.Transparent,
                ),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.78f),
                radius = (size.maxDimension * 0.60f).coerceAtLeast(1f),
            )
            onDrawBehind {
                drawRect(topGlow)
                drawRect(bottomGlow)
            }
        }
}

/**
 * Fallback for API < 31, previews, or missing sibling backdrop:
 * theme-keyed translucent substrate + whisper of top light (alpha <= 0.10). No fake strokes or diagonal gloss.
 */
private fun Modifier.canvasLiquidGlassChrome(
    shape: Shape,
    veilColor: Color,
    isDark: Boolean,
): Modifier = this
    .clip(shape)
    .background(veilColor, shape)
    .drawWithCache {
        val topLight = Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (isDark) 0.08f else 0.10f),
            0.35f to Color.Transparent,
            endY = size.height.coerceAtLeast(1f),
        )
        onDrawWithContent {
            drawContent()
            if (size.width > 0f && size.height > 0f) {
                drawRect(topLight)
            }
        }
    }
