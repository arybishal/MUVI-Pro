package com.muvipattern.studio.ui.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.muvipattern.studio.ui.StudioViewModel
import com.muvipattern.studio.ui.UiTags
import com.muvipattern.studio.ui.components.LiquidGlassSurface
import com.muvipattern.studio.ui.theme.LiquidGlassPreset
import com.muvipattern.studio.ui.theme.LocalPlayerBackdrop
import com.muvipattern.studio.ui.theme.Motion
import com.muvipattern.studio.ui.theme.Studio
import com.muvipattern.studio.ui.theme.spring

/**
 * LastWave-Native style main transport row:
 * circular Liquid Glass Previous (54dp) + wide Liquid Glass Play/Pause pill (56dp tall) + circular Liquid Glass Next (54dp).
 */
@Composable
internal fun LastWaveMainControls(
    vm: StudioViewModel,
    state: PlayerUi,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val port = vm.player
    val haptics = LocalHapticFeedback.current
    val backdrop = LocalPlayerBackdrop.current

    val prevInteraction = remember { MutableInteractionSource() }
    val isPrevPressed by prevInteraction.collectIsPressedAsState()
    val prevScale by animateFloatAsState(if (isPrevPressed) 0.85f else 1f, Motion.quick.spring(), label = "prevScale")

    val playInteraction = remember { MutableInteractionSource() }
    val isPlayPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (isPlayPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "playScale",
    )

    val nextInteraction = remember { MutableInteractionSource() }
    val isNextPressed by nextInteraction.collectIsPressedAsState()
    val nextScale by animateFloatAsState(if (isNextPressed) 0.85f else 1f, Motion.quick.spring(), label = "nextScale")

    val sideSize = 54.dp
    val gapSize = 16.dp
    val sideTint = if (isDark) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHighest
    val sideContent = if (isDark) Color.White.copy(alpha = 0.94f) else MaterialTheme.colorScheme.onSurface
    val pillTint = if (isDark) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primary
    val pillContent = if (isDark) Color.White else MaterialTheme.colorScheme.onPrimary

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val pillWidth = (maxWidth - sideSize * 2 - gapSize * 2).coerceIn(112.dp, 184.dp)
        Row(
            horizontalArrangement = Arrangement.spacedBy(gapSize, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiquidGlassSurface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    port.previous()
                },
                interactionSource = prevInteraction,
                shape = CircleShape,
                preset = LiquidGlassPreset.PlayerControls,
                backdrop = backdrop,
                tint = sideTint,
                contentColor = sideContent,
                modifier = Modifier
                    .size(sideSize)
                    .graphicsLayer { scaleX = prevScale; scaleY = prevScale }
                    .testTag("full-previous"),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous song", modifier = Modifier.size(28.dp))
                }
            }

            val pillShape = RoundedCornerShape(100)
            LiquidGlassSurface(
                onClick = {
                    haptics.performHapticFeedback(if (state.playing) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                    port.toggle()
                },
                interactionSource = playInteraction,
                shape = pillShape,
                preset = LiquidGlassPreset.FloatingControls,
                backdrop = backdrop,
                tint = pillTint,
                contentColor = pillContent,
                modifier = Modifier
                    .width(pillWidth)
                    .height(56.dp)
                    .graphicsLayer { scaleX = playScale; scaleY = playScale }
                    .testTag(UiTags.FULL_PLAY),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (state.buffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = LocalContentColor.current,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        PlayPauseIcon(state.playing, LocalContentColor.current, if (state.playing) "Pause" else "Play", size = 28.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.playing) "Pause" else "Play",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = LocalContentColor.current,
                        )
                    }
                }
            }

            LiquidGlassSurface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    port.next()
                },
                enabled = state.hasNext,
                interactionSource = nextInteraction,
                shape = CircleShape,
                preset = LiquidGlassPreset.PlayerControls,
                backdrop = backdrop,
                tint = sideTint,
                contentColor = sideContent,
                modifier = Modifier
                    .size(sideSize)
                    .graphicsLayer { scaleX = nextScale; scaleY = nextScale }
                    .testTag("full-next"),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next song", modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

/** State-aware Liquid Glass mode toggle button (Shuffle, Repeat, Lyrics, Queue, etc.). */
@Composable
internal fun LastWaveModeButton(
    active: Boolean,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp,
    shape: Shape = CircleShape,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, Motion.quick.spring(), label = "modeScale")
    val tint by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.86f)
        else if (isDark) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHighest,
        label = "modeTint",
    )
    val content by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.onPrimaryContainer
        else if (isDark) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface,
        label = "modeContent",
    )

    LiquidGlassSurface(
        onClick = {
            haptics.performHapticFeedback(if (active) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
            onClick()
        },
        interactionSource = interaction,
        shape = shape,
        preset = LiquidGlassPreset.PlayerControls,
        backdrop = LocalPlayerBackdrop.current,
        tint = tint,
        contentColor = content,
        modifier = modifier
            .size(44.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .semantics {
                contentDescription = description
                stateDescription = if (active) "On" else "Off"
            },
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
    }
}

/** Bottom utility bar matching LastWave Screen 2: Shuffle on left, centered [ EQ | Queue ] glass pill, Repeat on right. */
@Composable
internal fun LastWaveUtilityRow(
    vm: StudioViewModel,
    state: PlayerUi,
    pane: Pane,
    onPaneChange: (Pane) -> Unit,
    onOpenSheet: (String) -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val port = vm.player
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LastWaveModeButton(
            active = state.shuffle,
            description = if (state.shuffle) "Shuffle on" else "Shuffle off",
            icon = Icons.Outlined.Shuffle,
            onClick = { port.setShuffle(!state.shuffle) },
            isDark = isDark,
            modifier = Modifier.testTag("full-shuffle"),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LastWaveModeButton(
                active = false,
                description = "Equalizer",
                icon = Icons.Outlined.Equalizer,
                onClick = { onOpenSheet("eq") },
                isDark = isDark,
                shape = RoundedCornerShape(topStart = 100.dp, bottomStart = 100.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                modifier = Modifier.testTag("full-eq"),
            )
            LastWaveModeButton(
                active = pane == Pane.QUEUE,
                description = "Queue",
                icon = Icons.AutoMirrored.Outlined.QueueMusic,
                onClick = { onPaneChange(if (pane == Pane.QUEUE) Pane.COVER else Pane.QUEUE) },
                isDark = isDark,
                shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 100.dp, bottomEnd = 100.dp),
                modifier = Modifier.testTag("full-tab-queue"),
            )
        }
        LastWaveModeButton(
            active = state.repeat != Player.REPEAT_MODE_OFF,
            description = when (state.repeat) {
                Player.REPEAT_MODE_ALL -> "Repeat all"
                Player.REPEAT_MODE_ONE -> "Repeat one"
                else -> "Repeat off"
            },
            icon = if (state.repeat == Player.REPEAT_MODE_ONE) Icons.Outlined.RepeatOne else Icons.Outlined.Repeat,
            onClick = {
                port.setRepeat(
                    when (state.repeat) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    },
                )
            },
            isDark = isDark,
            modifier = Modifier.testTag("full-repeat"),
        )
    }
}
