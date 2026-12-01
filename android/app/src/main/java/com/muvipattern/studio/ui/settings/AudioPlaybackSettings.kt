package com.muvipattern.studio.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muvipattern.studio.PlaybackControls
import com.muvipattern.studio.music.services.AudioPlaybackState
import com.muvipattern.studio.music.services.AudioPlaybackStore
import com.muvipattern.studio.music.services.DOWNLOAD_QUALITY_OPTIONS
import com.muvipattern.studio.ui.Destination
import com.muvipattern.studio.ui.StudioViewModel

private enum class AudioPickerKind {
    WIFI, CELLULAR, DOWNLOAD, PLAYBACK_START, LOUDNESS, CROSSFADE
}

private fun apCardShape(index: Int, count: Int): RoundedCornerShape = when {
    count <= 1 -> RoundedCornerShape(22.dp)
    index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    index == count - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    else -> RoundedCornerShape(4.dp)
}

@Composable
fun AudioPlaybackSettingsGroup(
    vm: StudioViewModel,
    horizontalPadding: Dp = 16.dp,
    onOpenEqualizer: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val ap = remember(context) { AudioPlaybackStore.init(context) }
    val state by AudioPlaybackStore.state.collectAsStateWithLifecycle(initialValue = ap)
    val eq by vm.player.equalizer.collectAsStateWithLifecycle()
    var picker by remember { mutableStateOf<AudioPickerKind?>(null) }

    val pm = remember(context) { context.getSystemService(PowerManager::class.java) }
    val batteryUnrestricted = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else true
    }

    fun update(block: (AudioPlaybackState) -> AudioPlaybackState) {
        AudioPlaybackStore.update(context, block)
        PlaybackControls.notifyAudioSettingsChanged()
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Section 1: Audio & Streaming (14 items)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Audio & Streaming",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
            val total1 = 14
            ApNavRow(
                icon = Icons.Rounded.Wifi,
                title = "Wi-Fi streaming quality",
                subtitle = state.wifiQuality,
                shape = apCardShape(0, total1),
                onClick = { picker = AudioPickerKind.WIFI },
            )
            ApNavRow(
                icon = Icons.Rounded.CellTower,
                title = "Cellular streaming quality",
                subtitle = state.cellularQuality,
                shape = apCardShape(1, total1),
                onClick = { picker = AudioPickerKind.CELLULAR },
            )
            val selectedDl = DOWNLOAD_QUALITY_OPTIONS.firstOrNull { it.title == state.downloadQuality }
                ?: DOWNLOAD_QUALITY_OPTIONS[1]
            ApNavRow(
                icon = Icons.Rounded.CloudDownload,
                title = "Download Quality",
                subtitle = "${selectedDl.title} (${selectedDl.badge})",
                shape = apCardShape(2, total1),
                onClick = { picker = AudioPickerKind.DOWNLOAD },
            )
            ApNavRow(
                icon = Icons.Rounded.HighQuality,
                title = "Playback start",
                subtitle = state.playbackStartMode,
                shape = apCardShape(3, total1),
                onClick = { picker = AudioPickerKind.PLAYBACK_START },
            )
            ApSwitchRow(
                icon = Icons.Rounded.Tune,
                title = "Bit-Perfect Mode (Direct)",
                subtitle = "Bypass DSP and, with a USB DAC, route direct audio",
                checked = state.bitPerfectMode,
                shape = apCardShape(4, total1),
                onCheckedChange = { v -> update { it.copy(bitPerfectMode = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "AutoMix",
                subtitle = "Beat-matched mixes between consecutive tracks",
                checked = state.autoMixEnabled,
                shape = apCardShape(5, total1),
                onCheckedChange = { v -> update { it.copy(autoMixEnabled = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.Vibration,
                title = "Music Haptics",
                subtitle = "Physical rhythm synchronized tactile feedback",
                checked = state.musicHapticsEnabled,
                shape = apCardShape(6, total1),
                onCheckedChange = { v -> update { it.copy(musicHapticsEnabled = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.PlaylistPlay,
                title = "Autoplay similar songs",
                subtitle = "When the queue ends, keep playing similar tracks",
                checked = state.autoplaySimilar,
                shape = apCardShape(7, total1),
                onCheckedChange = { v -> update { it.copy(autoplaySimilar = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.Waves,
                title = "Crossfade",
                subtitle = if (state.crossfadeEnabled) "Blend tracks (${state.crossfadeSeconds}s overlap)" else "Blend the end of a track into the next",
                checked = state.crossfadeEnabled,
                shape = apCardShape(8, total1),
                onRowClick = { picker = AudioPickerKind.CROSSFADE },
                onCheckedChange = { v -> update { it.copy(crossfadeEnabled = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.PhoneAndroid,
                title = "Keep Screen Awake on Lyrics",
                subtitle = "Prevent screen from turning off while reading lyrics",
                checked = state.keepScreenAwakeOnLyrics,
                shape = apCardShape(9, total1),
                onCheckedChange = { v -> update { it.copy(keepScreenAwakeOnLyrics = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.StopCircle,
                title = "Stop Playback When App Closed",
                subtitle = if (state.stopOnAppClosed) "Stops when swiped away from recents" else "Playback continues in the background",
                checked = state.stopOnAppClosed,
                shape = apCardShape(10, total1),
                onCheckedChange = { v -> update { it.copy(stopOnAppClosed = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.VolumeMute,
                title = "Pause Playback at Volume Zero",
                subtitle = "Automatically pause playback when media volume hits 0",
                checked = state.pauseAtVolumeZero,
                shape = apCardShape(11, total1),
                onCheckedChange = { v -> update { it.copy(pauseAtVolumeZero = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.Lyrics,
                title = "Download Synced Lyrics",
                subtitle = "Save .lrc companion files & embed synced lyrics",
                checked = state.downloadSyncedLyrics,
                shape = apCardShape(12, total1),
                onCheckedChange = { v -> update { it.copy(downloadSyncedLyrics = v) } },
            )
            ApNavRow(
                icon = Icons.Rounded.Bolt,
                title = "Background Playback (Battery)",
                subtitle = if (batteryUnrestricted) "Unrestricted · Background playback protected" else "Restricted · Tap to exempt from battery optimization",
                shape = apCardShape(13, total1),
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                },
                            )
                        }
                    }
                },
            )
        }

        // Section 2: Output & Loudness (9 items)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Output & Loudness",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
            val total2 = 9
            ApSwitchRow(
                icon = Icons.Rounded.Usb,
                title = "USB Exclusive Output",
                subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) "Direct hardware routing to USB DAC" else "Requires Android 9+ USB DAC routing",
                checked = state.usbExclusiveOutput,
                shape = apCardShape(0, total2),
                onCheckedChange = { v -> update { it.copy(usbExclusiveOutput = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.Speaker,
                title = "Internal direct output",
                subtitle = if (state.internalDirectOutput) "On · Hi-Res direct internal path" else "Off · Like UAPP HiRes Direct",
                checked = state.internalDirectOutput,
                shape = apCardShape(1, total2),
                onCheckedChange = { v -> update { it.copy(internalDirectOutput = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.VolumeUp,
                title = "Software volume (USB DAC)",
                subtitle = if (state.softwareVolumeUsb) "Software gain control active" else "DAC hardware volume when off",
                checked = state.softwareVolumeUsb,
                shape = apCardShape(2, total2),
                onCheckedChange = { v -> update { it.copy(softwareVolumeUsb = v) } },
            )
            ApNavRow(
                icon = Icons.Rounded.GraphicEq,
                title = "Loudness Normalization",
                subtitle = if (state.loudnessNormalization == "Off") "Off · Play tagged tracks at original level" else "${state.loudnessNormalization} · Consistent volume",
                shape = apCardShape(3, total2),
                onClick = { picker = AudioPickerKind.LOUDNESS },
            )
            ApNavRow(
                icon = Icons.Rounded.Equalizer,
                title = "Equalizer",
                subtitle = if (eq.enabled) "On · Shape your sound across frequency bands" else "Off · Shape your sound across frequency bands",
                shape = apCardShape(4, total2),
                onClick = {
                    if (onOpenEqualizer != null) onOpenEqualizer()
                    else vm.navigate(Destination.MUSIC)
                },
            )
            ApSwitchRow(
                icon = Icons.Rounded.SurroundSound,
                title = "System Audio Effects",
                subtitle = "Let Dolby / system equalizer apps process audio",
                checked = state.systemAudioEffects,
                shape = apCardShape(5, total2),
                onCheckedChange = { v -> update { it.copy(systemAudioEffects = v) } },
            )
            ApSwitchRow(
                icon = Icons.Rounded.Waves,
                title = "Studio Master Clarity",
                subtitle = "Crystal-clear open sound enhancement",
                checked = state.studioMasterClarity,
                shape = apCardShape(6, total2),
                onCheckedChange = { v -> update { it.copy(studioMasterClarity = v) } },
            )
            ApNavRow(
                icon = Icons.Rounded.Headphones,
                title = "AutoEQ",
                subtitle = if (eq.enabled) "Active · Headphone target correction" else "Off · Correct your headphones frequency response",
                shape = apCardShape(7, total2),
                onClick = {
                    if (onOpenEqualizer != null) onOpenEqualizer()
                    else vm.navigate(Destination.MUSIC)
                },
            )
            ApSwitchRow(
                icon = Icons.Rounded.MoreHoriz,
                title = "Show Auto EQ in volume panel",
                subtitle = "Show AutoEQ & Parametric EQ shortcut in player controls",
                checked = state.showAutoEqInVolumePanel,
                shape = apCardShape(8, total2),
                onCheckedChange = { v -> update { it.copy(showAutoEqInVolumePanel = v) } },
            )
        }
    }

    when (picker) {
        AudioPickerKind.WIFI -> OptionListDialog(
            title = "Wi-Fi streaming quality",
            options = listOf("Hi-Res Lossless", "Lossless", "High (320 kbps)", "Standard (160 kbps)"),
            selected = state.wifiQuality,
            onSelect = { v -> update { it.copy(wifiQuality = v) }; picker = null },
            onDismiss = { picker = null },
        )
        AudioPickerKind.CELLULAR -> OptionListDialog(
            title = "Cellular streaming quality",
            options = listOf("Lossless", "Standard (320 kbps)", "Medium (192 kbps)", "Data Saver (96 kbps)"),
            selected = state.cellularQuality,
            onSelect = { v -> update { it.copy(cellularQuality = v) }; picker = null },
            onDismiss = { picker = null },
        )
        AudioPickerKind.DOWNLOAD -> DownloadQualitySheet(
            selectedTitle = state.downloadQuality,
            onSelect = { opt ->
                update { it.copy(downloadQuality = opt.title) }
                vm.updateSettings { s -> s.copy(defaultPreset = opt.preset) }
                picker = null
            },
            onDismiss = { picker = null },
        )
        AudioPickerKind.PLAYBACK_START -> OptionListDialog(
            title = "Playback start",
            options = listOf("Best quality first", "Fastest start first"),
            selected = state.playbackStartMode,
            onSelect = { v -> update { it.copy(playbackStartMode = v) }; picker = null },
            onDismiss = { picker = null },
        )
        AudioPickerKind.LOUDNESS -> OptionListDialog(
            title = "Loudness Normalization",
            options = listOf("Off", "ReplayGain", "LUFS (-14 dB)", "LUFS (-16 dB)"),
            selected = state.loudnessNormalization,
            onSelect = { v ->
                update { it.copy(loudnessNormalization = v) }
                vm.updateSettings { s -> s.copy(library = s.library.copy(normalize = v != "Off")) }
                picker = null
            },
            onDismiss = { picker = null },
        )
        AudioPickerKind.CROSSFADE -> {
            var secs by remember(state.crossfadeSeconds) { mutableStateOf(state.crossfadeSeconds.toFloat()) }
            AlertDialog(
                onDismissRequest = { picker = null },
                title = { Text("Crossfade duration") },
                text = {
                    Column {
                        Text("${secs.toInt()} seconds", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Slider(value = secs, onValueChange = { secs = it }, valueRange = 1f..12f, steps = 10)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        update { it.copy(crossfadeEnabled = true, crossfadeSeconds = secs.toInt()) }
                        picker = null
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { picker = null }) { Text("Cancel") } },
            )
        }
        null -> Unit
    }
}

@Composable
private fun ApNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ApIconBox(icon)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ApSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    shape: RoundedCornerShape,
    onRowClick: (() -> Unit)? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        onClick = { if (onRowClick != null) onRowClick() else onCheckedChange(!checked) },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ApIconBox(icon)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun ApIconBox(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun OptionListDialog(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(option) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = option == selected, onClick = { onSelect(option) })
                        Text(option, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DownloadQualitySheet(
    selectedTitle: String,
    onSelect: (com.muvipattern.studio.music.services.DownloadQualityOption) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DOWNLOAD_QUALITY_OPTIONS.forEach { opt ->
                val selected = opt.title == selectedTitle
                Surface(
                    onClick = { onSelect(opt) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    opt.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                                Surface(
                                    shape = RoundedCornerShape(100),
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                                ) {
                                    Text(
                                        opt.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Text(
                                opt.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
