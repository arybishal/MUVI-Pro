package com.muvipattern.studio.ui.settings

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muvipattern.studio.music.services.BUILTIN_MUSIC_SOURCES
import com.muvipattern.studio.music.services.JamSessionState
import com.muvipattern.studio.ui.Destination
import com.muvipattern.studio.ui.StudioViewModel
import com.muvipattern.studio.ui.UiTags
import kotlinx.coroutines.launch

private enum class ActiveServiceSheet {
    JAM,
    MODULES,
    SCROBBLERS,
    YOUTUBE_SYNC,
    SPOTIFY,
}

private fun serviceCardShape(index: Int, count: Int): RoundedCornerShape = when {
    count <= 1 -> RoundedCornerShape(22.dp)
    index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    index == count - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    else -> RoundedCornerShape(4.dp)
}

/**
 * Exact Collaboration & Social + Services & Add-ons section for Music Player settings:
 * - Collaboration & Social: Muvi Jam (Listen together in real-time)
 * - Services & Add-ons: Provider Modules, Scrobblers, YouTube & Sync, Spotify
 */
@Composable
fun MusicPlayerServicesGroup(vm: StudioViewModel, horizontalPadding: Dp = 16.dp) {
    val state by vm.musicServices.state.collectAsStateWithLifecycle()
    val jamState by vm.musicServices.jamState.collectAsStateWithLifecycle()
    val hasYtCookies by vm.engine.hasCookies.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf<ActiveServiceSheet?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .testTag(UiTags.setting("music-services")),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Collaboration & Social
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Collaboration & Social",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )
            ServiceActionCard(
                icon = Icons.Rounded.Groups,
                iconContainer = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = "Muvi Jam",
                subtitle = when (val j = jamState) {
                    is JamSessionState.Active -> "In Session: #${j.roomCode} · ${j.participants.size} listening"
                    is JamSessionState.Connecting -> "Connecting to Jam room..."
                    else -> "Listen together in real-time · Host or join"
                },
                shape = serviceCardShape(0, 1),
                onClick = { activeSheet = ActiveServiceSheet.JAM },
            )
        }

        // Services & Add-ons
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Services & Add-ons",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
            )
            ServiceActionCard(
                icon = Icons.Rounded.Extension,
                iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                title = "Provider Modules",
                subtitle = "Extra sources queried alongside YouTube Music (${state.enabledSources.size} active)",
                shape = serviceCardShape(0, 4),
                onClick = { activeSheet = ActiveServiceSheet.MODULES },
            )
            ServiceActionCard(
                icon = Icons.Rounded.Album,
                iconContainer = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = "Scrobblers",
                subtitle = if (state.anyScrobblerEnabled) {
                    "Active · ${state.scrobbleCount} scrobbles logged"
                } else {
                    "ListenBrainz, Libre.fm & Last.fm"
                },
                shape = serviceCardShape(1, 4),
                onClick = { activeSheet = ActiveServiceSheet.SCROBBLERS },
            )
            ServiceActionCard(
                icon = Icons.Rounded.CloudSync,
                iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                title = "YouTube & Sync",
                subtitle = if (hasYtCookies) {
                    "Signed in · Account, channels & ${state.ytAudioQuality} audio"
                } else {
                    "YouTube Music account, channels, history & sync"
                },
                shape = serviceCardShape(2, 4),
                onClick = { activeSheet = ActiveServiceSheet.YOUTUBE_SYNC },
            )
            ServiceActionCard(
                icon = Icons.Rounded.GraphicEq,
                iconContainer = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = "Spotify",
                subtitle = if (state.isSpotifyConnected) {
                    "Connected · Canvas, playlist imports & Liked Songs"
                } else {
                    "Account connection, Canvas, playlist imports"
                },
                shape = serviceCardShape(3, 4),
                onClick = { activeSheet = ActiveServiceSheet.SPOTIFY },
            )
        }
    }

    when (activeSheet) {
        ActiveServiceSheet.JAM -> MuviJamSheet(vm) { activeSheet = null }
        ActiveServiceSheet.MODULES -> ProviderModulesSheet(vm) { activeSheet = null }
        ActiveServiceSheet.SCROBBLERS -> ScrobblersSheet(vm) { activeSheet = null }
        ActiveServiceSheet.YOUTUBE_SYNC -> YouTubeSyncSheet(vm) { activeSheet = null }
        ActiveServiceSheet.SPOTIFY -> SpotifySheet(vm) { activeSheet = null }
        null -> Unit
    }
}

@Composable
private fun ServiceActionCard(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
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
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MuviJamSheet(vm: StudioViewModel, onDismiss: () -> Unit) {
    val state by vm.musicServices.state.collectAsStateWithLifecycle()
    val jamState by vm.musicServices.jamState.collectAsStateWithLifecycle()
    var displayName by remember(state.jamDisplayName) { mutableStateOf(state.jamDisplayName) }
    var serverUrl by remember(state.jamServerUrl) { mutableStateOf(state.jamServerUrl) }
    var joinCode by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Muvi Jam", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Listen together in real-time with friends. Host a room to broadcast your playback or join with a room code.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when (val j = jamState) {
                is JamSessionState.Active -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Room #${j.roomCode}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${j.participants.size} listening: ${j.participants.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            j.currentTrackTitle?.let {
                                Text("Now playing: $it", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    OutlinedButton(onClick = { vm.musicServices.leaveJamRoom() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Leave Jam Session")
                    }
                }
                is JamSessionState.Connecting -> {
                    Text("Connecting to ${j.roomCode ?: "new room"}...", style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = { vm.musicServices.leaveJamRoom() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel")
                    }
                }
                else -> {
                    if (j is JamSessionState.Error) {
                        Text(j.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        label = { Text("Jam server WebSocket URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                vm.musicServices.setJamConfig(displayName, serverUrl)
                                vm.musicServices.hostJamRoom()
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Host Room")
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = joinCode,
                            onValueChange = { joinCode = it.uppercase().take(8) },
                            label = { Text("Room code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = {
                                vm.musicServices.setJamConfig(displayName, serverUrl)
                                vm.musicServices.joinJamRoom(joinCode)
                            },
                        ) {
                            Text("Join")
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderModulesSheet(vm: StudioViewModel, onDismiss: () -> Unit) {
    val state by vm.musicServices.state.collectAsStateWithLifecycle()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Provider Modules", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Extra catalog and metadata sources queried alongside YouTube Music for matching, lyrics, and playlist imports.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            BUILTIN_MUSIC_SOURCES.forEach { source ->
                val enabled = source.id in state.enabledSources
                Surface(
                    onClick = { vm.musicServices.toggleSource(source.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(source.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(source.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = enabled, onCheckedChange = { vm.musicServices.toggleSource(source.id) })
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScrobblersSheet(vm: StudioViewModel, onDismiss: () -> Unit) {
    val state by vm.musicServices.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var lbEnabled by remember(state.listenBrainzEnabled) { mutableStateOf(state.listenBrainzEnabled) }
    var lbToken by remember(state.listenBrainzToken) { mutableStateOf(state.listenBrainzToken) }
    var lbUrl by remember(state.listenBrainzUrl) { mutableStateOf(state.listenBrainzUrl) }
    var lbTestResult by remember { mutableStateOf<String?>(null) }

    var libreEnabled by remember(state.libreFmEnabled) { mutableStateOf(state.libreFmEnabled) }
    var libreUser by remember(state.libreFmUsername) { mutableStateOf(state.libreFmUsername) }
    var lastEnabled by remember(state.lastFmEnabled) { mutableStateOf(state.lastFmEnabled) }
    var lastUser by remember(state.lastFmUsername) { mutableStateOf(state.lastFmUsername) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Scrobblers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (state.lastScrobbleStatus.isNotBlank()) {
                Text(state.lastScrobbleStatus, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }

            // ListenBrainz
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ListenBrainz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Open-source music history & recommendations", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = lbEnabled, onCheckedChange = {
                            lbEnabled = it
                            vm.musicServices.setListenBrainz(it, lbToken, lbUrl)
                        })
                    }
                    OutlinedTextField(
                        value = lbToken,
                        onValueChange = { lbToken = it },
                        label = { Text("User Token") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = lbUrl,
                        onValueChange = { lbUrl = it },
                        label = { Text("Server URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            vm.musicServices.setListenBrainz(lbEnabled, lbToken, lbUrl)
                            scope.launch {
                                lbTestResult = "Validating..."
                                val res = vm.musicServices.testListenBrainz(lbToken, lbUrl)
                                lbTestResult = res.fold(onSuccess = { it }, onFailure = { "Failed: ${it.message}" })
                            }
                        }) {
                            Text("Save & Test")
                        }
                        lbTestResult?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(Alignment.CenterVertically))
                        }
                    }
                }
            }

            // Libre.fm & Last.fm
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Libre.fm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("GNU FM scrobbling", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = libreEnabled, onCheckedChange = {
                            libreEnabled = it
                            vm.musicServices.setLibreFm(it, libreUser, state.libreFmSessionKey)
                        })
                    }
                    OutlinedTextField(
                        value = libreUser,
                        onValueChange = { libreUser = it; vm.musicServices.setLibreFm(libreEnabled, it, state.libreFmSessionKey) },
                        label = { Text("Libre.fm username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Last.fm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Track plays to your Last.fm profile", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = lastEnabled, onCheckedChange = {
                            lastEnabled = it
                            vm.musicServices.setLastFm(it, lastUser, state.lastFmSessionKey)
                        })
                    }
                    OutlinedTextField(
                        value = lastUser,
                        onValueChange = { lastUser = it; vm.musicServices.setLastFm(lastEnabled, it, state.lastFmSessionKey) },
                        label = { Text("Last.fm username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun YouTubeSyncSheet(vm: StudioViewModel, onDismiss: () -> Unit) {
    val state by vm.musicServices.state.collectAsStateWithLifecycle()
    val hasYtCookies by vm.engine.hasCookies.collectAsStateWithLifecycle()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("YouTube & Sync", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (hasYtCookies) "YouTube account connected" else "Not signed in",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            if (hasYtCookies) "Session cookies active for YouTube Music & private playlists" else "Sign in to access personal mixes & playlists",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (hasYtCookies) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Button(
                onClick = {
                    onDismiss()
                    vm.openSettings(SettingsTarget(SettingsCategory.DOWNLOADS, SettingsGroups.SIGN_IN))
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (hasYtCookies) "Manage YouTube Sign-In" else "Sign in to YouTube Music")
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Auto-sync playlists", style = MaterialTheme.typography.bodyLarge)
                    Text("Keep followed channels and playlists refreshed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = state.ytAutoSync,
                    onCheckedChange = { vm.musicServices.setYouTubeSync(it, state.ytSyncHistory, state.ytAudioQuality) },
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sync playback history", style = MaterialTheme.typography.bodyLarge)
                    Text("Feed listens into Personalized Quick Picks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = state.ytSyncHistory,
                    onCheckedChange = { vm.musicServices.setYouTubeSync(state.ytAutoSync, it, state.ytAudioQuality) },
                )
            }
            Text("Preferred streaming quality", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Best", "High", "Balanced").forEach { q ->
                    FilterChip(
                        selected = state.ytAudioQuality == q,
                        onClick = { vm.musicServices.setYouTubeSync(state.ytAutoSync, state.ytSyncHistory, q) },
                        label = { Text(q) },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpotifySheet(vm: StudioViewModel, onDismiss: () -> Unit) {
    val state by vm.musicServices.state.collectAsStateWithLifecycle()
    var spDc by remember(state.spotifySpDc) { mutableStateOf(state.spotifySpDc) }
    var playlistUrl by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Spotify", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Connect your Spotify session (sp_dc) for Canvas loops and Liked Songs, or import any public Spotify playlist or album URL directly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = spDc,
                onValueChange = { spDc = it },
                label = { Text("Spotify sp_dc cookie (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.musicServices.setSpotify(spDc, state.spotifyCanvasEnabled, state.spotifySyncLiked) }) {
                    Text(if (state.isSpotifyConnected) "Update Session" else "Connect")
                }
                if (state.isSpotifyConnected) {
                    OutlinedButton(onClick = { vm.musicServices.disconnectSpotify(); spDc = "" }) {
                        Text("Disconnect")
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Spotify Canvas", style = MaterialTheme.typography.bodyLarge)
                    Text("Animated looping visuals in Full Player", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = state.spotifyCanvasEnabled,
                    onCheckedChange = { vm.musicServices.setSpotify(state.spotifySpDc, it, state.spotifySyncLiked) },
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sync Liked Songs", style = MaterialTheme.typography.bodyLarge)
                    Text("Match liked tracks onto YouTube Music", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = state.spotifySyncLiked,
                    onCheckedChange = { vm.musicServices.setSpotify(state.spotifySpDc, state.spotifyCanvasEnabled, it) },
                )
            }
            OutlinedTextField(
                value = playlistUrl,
                onValueChange = { playlistUrl = it },
                label = { Text("Import Spotify playlist or album URL") },
                placeholder = { Text("https://open.spotify.com/playlist/...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    val url = playlistUrl.trim()
                    if (url.isNotEmpty()) {
                        onDismiss()
                        vm.navigate(Destination.DOWNLOADS)
                        vm.onDraftChange(url)
                        vm.inspect()
                    }
                },
                enabled = playlistUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Import via MUVI Engine")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
