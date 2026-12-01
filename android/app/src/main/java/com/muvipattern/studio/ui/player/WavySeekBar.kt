package com.muvipattern.studio.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muvipattern.studio.ui.StudioViewModel
import com.muvipattern.studio.ui.UiTags
import com.muvipattern.studio.ui.library.LibraryViews
import com.muvipattern.studio.ui.theme.Studio
import com.muvipattern.studio.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

private const val WAVE_FRAME_MS = 33L
private const val WAVE_CLOCK_WRAP_NANOS = 60_000_000_000L

private fun Color.ensureLuminous(minLightness: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (red * 255).toInt().coerceIn(0, 255),
        (green * 255).toInt().coerceIn(0, 255),
        (blue * 255).toInt().coerceIn(0, 255),
        hsv,
    )
    if (hsv[2] < minLightness) hsv[2] = minLightness
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun Color.shiftTonal(lightnessDelta: Float, saturationScale: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (red * 255).toInt().coerceIn(0, 255),
        (green * 255).toInt().coerceIn(0, 255),
        (blue * 255).toInt().coerceIn(0, 255),
        hsv,
    )
    val originalSaturation = hsv[1]
    hsv[1] = (hsv[1] * saturationScale).coerceIn(if (originalSaturation > 0.05f) 0.15f else 0f, 1f)
    hsv[2] = (hsv[2] + lightnessDelta).coerceIn(0.25f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

/**
 * Rolling three-layer gradient wave progress track (ported from LastWave-Native).
 * Waves flatten smoothly while scrubbing; [fraction] is read in draw phase to avoid recomposing on ticks.
 */
@Composable
internal fun WavyProgressTrack(
    fraction: () -> Float,
    isPlaying: Boolean,
    dragging: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    tertiaryColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val primary = remember(primaryColor, isDark) {
        if (isDark) primaryColor.ensureLuminous(0.55f) else primaryColor
    }
    val secondary = remember(secondaryColor, isDark) {
        if (isDark) secondaryColor.ensureLuminous(0.45f) else secondaryColor
    }
    val tertiary = remember(tertiaryColor, isDark) {
        if (isDark) tertiaryColor.ensureLuminous(0.40f) else tertiaryColor
    }
    val inactiveColor = (if (isDark) Color.White else Color.Black).copy(alpha = 0.22f)
    val layer1 = remember(tertiary) {
        listOf(
            tertiary.shiftTonal(+0.18f, 0.85f).copy(alpha = 0.42f),
            tertiary.shiftTonal(-0.06f, 1.15f).copy(alpha = 0.32f),
        )
    }
    val layer2 = remember(secondary) {
        listOf(
            secondary.shiftTonal(-0.08f, 1.15f).copy(alpha = 0.72f),
            secondary.shiftTonal(+0.18f, 0.85f).copy(alpha = 0.62f),
        )
    }
    val layer3 = remember(primary) {
        listOf(
            primary.shiftTonal(+0.20f, 0.90f).copy(alpha = 0.96f),
            primary.shiftTonal(-0.05f, 1.15f).copy(alpha = 0.90f),
        )
    }
    val thumbColor = remember(primary) { primary.shiftTonal(+0.06f, 1.05f) }

    val waveClockSeconds = remember { mutableFloatStateOf(0f) }
    val wavesActive = isPlaying && !dragging && !Studio.reducedMotion
    LaunchedEffect(wavesActive) {
        waveClockSeconds.floatValue = 0f
        if (!wavesActive) return@LaunchedEffect
        var startNanos = -1L
        while (true) {
            withFrameNanos { now ->
                if (startNanos < 0L) startNanos = now
                waveClockSeconds.floatValue = ((now - startNanos) % WAVE_CLOCK_WRAP_NANOS) / 1_000_000_000f
            }
            delay(WAVE_FRAME_MS)
        }
    }

    val amp1 by animateFloatAsState(if (dragging) 1.2f else 11f, tween(180), label = "Amp1")
    val amp2 by animateFloatAsState(if (dragging) 1.2f else 8.5f, tween(180), label = "Amp2")
    val amp3 by animateFloatAsState(if (dragging) 1.2f else 6.5f, tween(180), label = "Amp3")

    val contour1 = remember { Path() }
    val contour2 = remember { Path() }
    val contour3 = remember { Path() }

    Canvas(modifier = modifier) {
        val width = size.width
        val centerY = size.height / 2f + 4.dp.toPx()
        val thumbX = (fraction().coerceIn(0f, 1f) * width).coerceIn(0f, width)
        val trackPx = 4.dp.toPx()
        val half = trackPx / 2f
        val topY = centerY - half

        drawLine(inactiveColor, Offset(0f, centerY), Offset(width, centerY), trackPx, StrokeCap.Round)

        if (thumbX > 0f) {
            val t = waveClockSeconds.floatValue
            val p1 = t * 2f * PI.toFloat() / 3.4f
            val p2 = -t * 2f * PI.toFloat() / 2.6f + 1.2f
            val p3 = t * 2f * PI.toFloat() / 4.2f + 2.5f

            val a1 = amp1.dp.toPx()
            val a2 = amp2.dp.toPx()
            val a3 = amp3.dp.toPx()
            val stepPx = 3.dp.toPx()
            val steps = (thumbX / stepPx).toInt().coerceAtLeast(2)

            contour1.reset(); contour2.reset(); contour3.reset()
            for (i in 0..steps) {
                val x = (i.toFloat() / steps) * thumbX
                val nx = x / width.coerceAtLeast(1f)
                val env = sin(nx * PI.toFloat()).coerceAtLeast(0.15f)
                val y1 = topY - (sin(nx * 10f + p1) * 0.5f + 0.5f) * a1 * env
                val y2 = topY - (sin(nx * 14f + p2) * 0.5f + 0.5f) * a2 * env
                val y3 = topY - (sin(nx * 18f + p3) * 0.5f + 0.5f) * a3 * env
                if (i == 0) {
                    contour1.moveTo(x, y1)
                    contour2.moveTo(x, y2)
                    contour3.moveTo(x, y3)
                } else {
                    contour1.lineTo(x, y1)
                    contour2.lineTo(x, y2)
                    contour3.lineTo(x, y3)
                }
            }
            contour1.lineTo(thumbX, topY + half); contour1.lineTo(0f, topY + half); contour1.close()
            contour2.lineTo(thumbX, topY + half); contour2.lineTo(0f, topY + half); contour2.close()
            contour3.lineTo(thumbX, topY + half); contour3.lineTo(0f, topY + half); contour3.close()

            clipRect(0f, 0f, thumbX, size.height) {
                drawPath(contour1, Brush.verticalGradient(layer1))
                drawPath(contour2, Brush.verticalGradient(layer2))
                drawPath(contour3, Brush.verticalGradient(layer3))
                drawPath(contour3, primary, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        val thumbRadius = if (dragging) 8.dp.toPx() else 5.5.dp.toPx()
        drawCircle(thumbColor, thumbRadius, Offset(thumbX, centerY))
        drawCircle(Color.White.copy(alpha = 0.85f), thumbRadius * 0.42f, Offset(thumbX, centerY))
    }
}

/** Interactive Wavy SeekBar with aligned tabular elapsed/total timestamps. */
@Composable
internal fun WavySeekBar(
    vm: StudioViewModel,
    isPlaying: Boolean,
    accentColor: Color,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary,
    tertiaryColor: Color = MaterialTheme.colorScheme.tertiary,
    modifier: Modifier = Modifier,
) {
    val position by vm.player.position.collectAsStateWithLifecycle()
    var dragging by remember { mutableStateOf<Float?>(null) }
    val duration = position.durationMs.coerceAtLeast(1L)
    val fraction = dragging ?: (position.positionMs.toFloat() / duration).coerceIn(0f, 1f)
    val enabled = position.durationMs > 0
    val shownMs = (fraction * duration).toLong()
    val latestDuration by rememberUpdatedState(duration)
    val isDark = Studio.colors.dark
    val timeStyle = MaterialTheme.typography.labelSmall.tabular()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(UiTags.FULL_SEEK)
                .semantics {
                    stateDescription = "${LibraryViews.mmss(shownMs / 1000.0)} of ${LibraryViews.mmss(position.durationMs / 1000.0)}"
                    progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f, steps = 19)
                    if (enabled) setProgress { value -> vm.player.seekTo((value.coerceIn(0f, 1f) * latestDuration).toLong()); true }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        vm.player.seekTo(((offset.x / size.width).coerceIn(0f, 1f) * latestDuration).toLong())
                    }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> dragging = (offset.x / size.width).coerceIn(0f, 1f) },
                        onDragEnd = { dragging?.let { vm.player.seekTo((it * latestDuration).toLong()) }; dragging = null },
                        onDragCancel = { dragging = null },
                    ) { change, _ ->
                        change.consume()
                        dragging = (change.position.x / size.width).coerceIn(0f, 1f)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            WavyProgressTrack(
                fraction = { fraction },
                isPlaying = isPlaying,
                dragging = dragging != null,
                primaryColor = accentColor,
                secondaryColor = secondaryColor,
                tertiaryColor = tertiaryColor,
                isDark = isDark,
                modifier = Modifier.fillMaxWidth().height(36.dp),
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val remainingMs = (position.durationMs - shownMs).coerceAtLeast(0L)
            Text(LibraryViews.mmss(shownMs / 1000.0), style = timeStyle, color = muted)
            Text("-${LibraryViews.mmss(remainingMs / 1000.0)}", style = timeStyle, color = muted)
        }
    }
}
