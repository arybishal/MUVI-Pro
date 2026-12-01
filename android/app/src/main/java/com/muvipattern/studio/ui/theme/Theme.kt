package com.muvipattern.studio.ui.theme

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * COBALT ATELIER (dev-docs/plans/MAIN-REDESIGN.md): ink graphite or porcelain canvas, slate/white surfaces that separate by
 * tone (hairlines only where rows need them), one cobalt accent for the primary action, selection and progress.
 * Artwork supplies the rest of the colour. Manrope headings, Inter text, tabular figures for sizes/speeds/times,
 * 12dp corners. Elevation only for the player bar, menus and dialogs.
 */

private val InkDark = darkColorScheme(
    primary = Color(0xFF9E86FF),
    onPrimary = Color(0xFF141122),
    primaryContainer = Color(0xFF2D244D),
    onPrimaryContainer = Color(0xFFEBE4FF),
    secondary = Color(0xFFABA4C2),
    onSecondary = Color(0xFF13111C),
    secondaryContainer = Color(0xFF262238),
    onSecondaryContainer = Color(0xFFF3EFFD),
    tertiary = Color(0xFF3CCB7F),
    onTertiary = Color(0xFF072B19),
    tertiaryContainer = Color(0xFF15402B),
    onTertiaryContainer = Color(0xFFBDF7D8),
    background = Color(0xFF0F0D15),
    onBackground = Color(0xFFF3EFFD),
    surface = Color(0xFF0F0D15),
    onSurface = Color(0xFFF3EFFD),
    surfaceVariant = Color(0xFF1D192B),
    onSurfaceVariant = Color(0xFFABA4C2),
    surfaceTint = Color(0xFF9E86FF),
    surfaceBright = Color(0xFF2B263E),
    surfaceDim = Color(0xFF0A090F),
    surfaceContainerLowest = Color(0xFF0A090F),
    surfaceContainerLow = Color(0xFF161320),
    surfaceContainer = Color(0xFF1A1726),
    surfaceContainerHigh = Color(0xFF231F33),
    surfaceContainerHighest = Color(0xFF2C2740),
    inverseSurface = Color(0xFFF3EFFD),
    inverseOnSurface = Color(0xFF16141E),
    inversePrimary = Color(0xFF8C72F8),
    outline = Color(0xFF665E80),
    outlineVariant = Color(0xFF2E2942),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5C1A1A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

private val PaperLight = lightColorScheme(
    primary = Color(0xFF8C72F8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8E1FE),
    onPrimaryContainer = Color(0xFF2D1B75),
    secondary = Color(0xFF5F5A70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFE8FA),
    onSecondaryContainer = Color(0xFF16141E),
    tertiary = Color(0xFF3CCB7F),
    onTertiary = Color(0xFF0B2B1B),
    tertiaryContainer = Color(0xFFD5F7E5),
    onTertiaryContainer = Color(0xFF0B3B22),
    background = Color(0xFFF5EFFD),
    onBackground = Color(0xFF16141E),
    surface = Color(0xFFF5EFFD),
    onSurface = Color(0xFF16141E),
    surfaceVariant = Color(0xFFEFE8FA),
    onSurfaceVariant = Color(0xFF6B667A),
    surfaceTint = Color(0xFF8C72F8),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE6DDF7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF7FE),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEFE8FA),
    surfaceContainerHighest = Color(0xFFE6DDF7),
    inverseSurface = Color(0xFF15131E),
    inverseOnSurface = Color(0xFFF5EFFD),
    inversePrimary = Color(0xFFB4A3FB),
    outline = Color(0xFF8E87A3),
    outlineVariant = Color(0xFFE8E0F5),
    error = Color(0xFFD9383A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCE4E4),
    onErrorContainer = Color(0xFF410E0B),
    scrim = Color(0xFF000000),
)
/** Product roles Material does not name: the one strong action fill, raised panes and outcomes. */
@Immutable
data class StudioColors(
    val action: Color,
    val onAction: Color,
    val raised: Color,
    val success: Color,
    val warning: Color,
    val separator: Color,
    val dark: Boolean,
    val accentText: Color = if (dark) Color(0xFFB4A3FB) else Color(0xFF6B4EE6),
    val bentoViolet: Color = Color(0xFF8C72F8),
    val bentoAmber: Color = Color(0xFFFCD34D),
    val bentoPink: Color = Color(0xFFEC9BF7),
    val bentoMint: Color = Color(0xFF3CCB7F),
    val navPill: Color = Color(0xFF15131E),
)

val LocalStudioColors = staticCompositionLocalOf {
    StudioColors(Color(0xFF9E86FF), Color(0xFF141122), Color(0xFF1A1726), Color(0xFF3CCB7F), Color(0xFFFCD34D), Color(0xFF2E2942), true)
}

/** True when the user disabled animations (Developer options or accessibility "Remove animations"). */
val LocalReducedMotion = staticCompositionLocalOf { false }

/** True when iOS-style Translucent Liquid Glass chrome is enabled in Appearance settings. */
val LocalLiquidGlass = staticCompositionLocalOf { true }

object Studio {
    val colors: StudioColors @Composable get() = LocalStudioColors.current
    val reducedMotion: Boolean @Composable get() = LocalReducedMotion.current
}

private val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** Tabular figures keep sizes, speeds and ETAs from jittering while they change. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

enum class ThemeMode(val wire: String, val label: String) {
    SYSTEM("system", "System"), LIGHT("light", "Light"), DARK("dark", "Dark");
    companion object { fun of(value: String?) = entries.firstOrNull { it.wire == value } ?: SYSTEM }
}

enum class AccentMode(val wire: String) {
    DYNAMIC("dynamic"), MANUAL("manual"), MONOCHROME("monochrome");
    companion object { fun of(value: String?) = entries.firstOrNull { it.wire == value } ?: MANUAL }
}

fun supportsDynamicColor() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

private fun parseHexOrDefault(hex: String): Color {
    val clean = if (hex.startsWith("#")) hex else "#$hex"
    return Color(runCatching { android.graphics.Color.parseColor(clean) }.getOrDefault(0xFF7C4DFF.toInt()))
}

private fun toneOf(color: Color, lightness: Float, saturationScale: Float = 1f): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV((color.red * 255).toInt(), (color.green * 255).toInt(), (color.blue * 255).toInt(), hsv)
    hsv[1] = (hsv[1] * saturationScale).coerceIn(0f, 1f)
    hsv[2] = lightness.coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

@Composable
fun MuviTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    pureBlack: Boolean = false,
    liquidGlass: Boolean = true,
    accentMode: AccentMode = AccentMode.MANUAL,
    accentHex: String = "#7C4DFF",
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val effectiveDynamic = (dynamicColor || accentMode == AccentMode.DYNAMIC) && supportsDynamicColor()
    val base0: ColorScheme = when {
        effectiveDynamic && dark -> dynamicDarkColorScheme(context)
        effectiveDynamic -> dynamicLightColorScheme(context)
        dark -> InkDark
        else -> PaperLight
    }
    val base: ColorScheme = when {
        effectiveDynamic -> base0
        accentMode == AccentMode.MONOCHROME -> if (dark) {
            base0.copy(
                primary = Color(0xFFE4E4E8), onPrimary = Color(0xFF141418),
                primaryContainer = Color(0xFF2C2C34), onPrimaryContainer = Color(0xFFF4F4F8),
                surfaceTint = Color(0xFFE4E4E8),
            )
        } else {
            base0.copy(
                primary = Color(0xFF1E1E24), onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE4E4EA), onPrimaryContainer = Color(0xFF141418),
                surfaceTint = Color(0xFF1E1E24),
            )
        }
        else -> {
            val seed = parseHexOrDefault(accentHex)
            if (dark) {
                base0.copy(
                    primary = toneOf(seed, 0.88f, 0.72f),
                    onPrimary = toneOf(seed, 0.16f, 0.90f),
                    primaryContainer = toneOf(seed, 0.30f, 0.85f),
                    onPrimaryContainer = toneOf(seed, 0.95f, 0.40f),
                    surfaceTint = toneOf(seed, 0.88f, 0.72f),
                )
            } else {
                base0.copy(
                    primary = toneOf(seed, 0.62f, 0.95f),
                    onPrimary = Color.White,
                    primaryContainer = toneOf(seed, 0.94f, 0.35f),
                    onPrimaryContainer = toneOf(seed, 0.25f, 0.95f),
                    surfaceTint = toneOf(seed, 0.62f, 0.95f),
                )
            }
        }
    }
    // Pure black: true black canvas for OLED screens, raised surfaces stepping up from it. Dark theme only.
    val scheme = if (pureBlack && dark) base.copy(
        background = Color.Black, surface = Color.Black, surfaceDim = Color.Black, surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0A0A0C), surfaceContainer = Color(0xFF111114), surfaceContainerHigh = Color(0xFF18181C), surfaceContainerHighest = Color(0xFF202026),
    ) else base
    val studio = when {
        effectiveDynamic || accentMode != AccentMode.MANUAL -> StudioColors(
            action = scheme.primary, onAction = scheme.onPrimary,
            raised = if (dark) scheme.surfaceContainer else scheme.surfaceContainerLowest,
            success = if (dark) Color(0xFF8FD8B4) else Color(0xFF1E7A4C),
            warning = if (dark) Color(0xFFF2C46D) else Color(0xFF8A5A00),
            separator = scheme.outlineVariant, dark = dark, accentText = scheme.primary,
        )
        dark -> StudioColors(scheme.primary, scheme.onPrimary, if (pureBlack) Color(0xFF111114) else Color(0xFF1A1726), Color(0xFF3CCB7F), Color(0xFFFCD34D), Color(0xFF2E2942), true, accentText = scheme.primary)
        else -> StudioColors(scheme.primary, scheme.onPrimary, Color(0xFFFFFFFF), Color(0xFF22A861), Color(0xFFB57C00), Color(0xFFE8E0F5), false, accentText = scheme.primary)
    }
    val reduced = remember(context) {
        try { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
        catch (_: Exception) { false }
    }
    CompositionLocalProvider(
        LocalStudioColors provides studio,
        LocalReducedMotion provides reduced,
        LocalLiquidGlass provides liquidGlass,
    ) {
        MaterialTheme(colorScheme = scheme, typography = remember { studioTypography() }, shapes = StudioShapes, content = content)
    }
}
