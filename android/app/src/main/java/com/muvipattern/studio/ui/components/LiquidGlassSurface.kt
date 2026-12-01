package com.muvipattern.studio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.muvipattern.studio.ui.theme.LiquidGlassPreset
import com.muvipattern.studio.ui.theme.LocalBackdrop
import com.muvipattern.studio.ui.theme.Studio
import com.muvipattern.studio.ui.theme.liquidGlassChrome

/**
 * Floating chrome surface with liquid glass optics.
 * Outer clickable Surface owns the >= 48dp touch target and semantics;
 * inner non-clickable Surface owns the glass modifier, shape clip, and subtle tint.
 */
@Composable
fun LiquidGlassSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    preset: LiquidGlassPreset = LiquidGlassPreset.FloatingControls,
    backdrop: Backdrop? = LocalBackdrop.current,
    tint: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    contentPadding: Dp = 0.dp,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = Studio.colors.dark
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = Color.Transparent,
        contentColor = contentColor,
        interactionSource = interactionSource,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Surface(
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            border = border,
            modifier = Modifier.liquidGlassChrome(
                shape = shape,
                preset = preset,
                backdrop = backdrop,
                tint = tint,
                isDark = isDark,
            ),
        ) {
            Box(
                modifier = Modifier.padding(contentPadding),
                contentAlignment = Alignment.Center,
                content = content,
            )
        }
    }
}

/** Floating circular icon button with >= 48dp touch target and liquid glass optics. */
@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 44.dp,
    backdrop: Backdrop? = LocalBackdrop.current,
    tint: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    LiquidGlassSurface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        preset = LiquidGlassPreset.FloatingControls,
        backdrop = backdrop,
        tint = tint,
        contentColor = contentColor,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.defaultMinSize(minWidth = size, minHeight = size),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}
