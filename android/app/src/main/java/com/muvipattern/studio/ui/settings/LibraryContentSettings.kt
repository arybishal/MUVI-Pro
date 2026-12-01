package com.muvipattern.studio.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muvipattern.studio.music.services.ALL_HOME_SECTIONS
import com.muvipattern.studio.music.services.LibraryContentStore
import com.muvipattern.studio.ui.Destination
import com.muvipattern.studio.ui.StudioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class LcSheet {
    HOME_SECTIONS,
    EXCLUDED_SONGS,
    IMPORT_YOUTUBE,
    IMPORT_SPOTIFY_APPLE,
}

private fun lcCardShape(index: Int, count: Int): RoundedCornerShape = when {
    count <= 1 -> RoundedCornerShape(22.dp)
    index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    index == count - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    else -> RoundedCornerShape(4.dp)
}

@Composable
fun LibraryContentGroup(vm: StudioViewModel) {
    val context = LocalContext.current
    val initial = remember(context) { LibraryContentStore.init(context) }
    val state by LibraryContentStore.state.collectAsStateWithLifecycle(initialValue = initial)
    val scope = rememberCoroutineScope()
    var activeSheet by remember { mutableStateOf<LcSheet?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val imported = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.useLines { lines ->
                        lines.map { it.trim() }
                            .filter { it.isNotEmpty() && !it.startsWith("#") }
                            .toList()
                    }.orEmpty()
                }.getOrDefault(emptyList())
            }
            val links = imported.filter { it.startsWith("http://") || it.startsWith("https://") }
            if (links.isNotEmpty()) {
                vm.navigate(Destination.DOWNLOADS)
                vm.onDraftChange(links.take(50).joinToString("\n"))
                vm.inspect()
                vm.say("Loaded ${links.size} links from playlist file.")
            } else if (imported.isNotEmpty()) {
                vm.say("Read ${imported.size} entries from playlist file.")
            } else {
                vm.say("Playlist file had no readable entries.")
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Home & Organization
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Home & Organization",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
            LcNavRow(
                icon = Icons.Rounded.GridView,
                title = "Home sections",
                subtitle = "${state.visibleSections.size} of ${ALL_HOME_SECTIONS.size} sections visible",
                shape = lcCardShape(0, 2),
                onClick = { activeSheet = LcSheet.HOME_SECTIONS },
            )
            LcNavRow(
                icon = Icons.Rounded.Block,
                title = "Excluded Songs",
                subtitle = "${state.excludedSongs.size} songs excluded",
                shape = lcCardShape(1, 2),
                onClick = { activeSheet = LcSheet.EXCLUDED_SONGS },
            )
        }

        // Content
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Content",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
            Surface(
                onClick = { LibraryContentStore.update(context) { it.copy(showPodcasts = !it.showPodcasts) } },
                shape = lcCardShape(0, 1),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    LcIconBox(Icons.Rounded.Mic)
                    Column(Modifier.weight(1f)) {
                        Text("Podcasts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Show podcast shelves, shows & episodes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Switch(
                        checked = state.showPodcasts,
                        onCheckedChange = { v -> LibraryContentStore.update(context) { it.copy(showPodcasts = v) } },
                    )
                }
            }
        }

        // Library & Playlist Imports
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Library & Playlist Imports",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
            LcNavRow(
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                title = "Import from YouTube Music",
                subtitle = "Search, browse, or paste playlist URL",
                shape = lcCardShape(0, 3),
                onClick = { activeSheet = LcSheet.IMPORT_YOUTUBE },
            )
            LcNavRow(
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                title = "Import from Spotify / Apple Music",
                subtitle = "Paste a public playlist link",
                shape = lcCardShape(1, 3),
                onClick = { activeSheet = LcSheet.IMPORT_SPOTIFY_APPLE },
            )
            LcNavRow(
                icon = Icons.Rounded.Download,
                title = "Import Playlist from File",
                subtitle = "CSV, TSV, M3U/M3U8, or TXT · universal import",
                shape = lcCardShape(2, 3),
                onClick = { filePicker.launch(arrayOf("text/*", "audio/x-mpegurl", "*/*")) },
            )
        }
    }

    when (activeSheet) {
        LcSheet.HOME_SECTIONS -> HomeSectionsSheet(
            visible = state.visibleSections,
            onToggle = { name ->
                LibraryContentStore.update(context) { s ->
                    val next = if (name in s.visibleSections) s.visibleSections - name else s.visibleSections + name
                    s.copy(visibleSections = next)
                }
            },
            onShowAll = { LibraryContentStore.update(context) { it.copy(visibleSections = ALL_HOME_SECTIONS.toSet()) } },
            onDismiss = { activeSheet = null },
        )
        LcSheet.EXCLUDED_SONGS -> ExcludedSongsSheet(
            excluded = state.excludedSongs,
            onAdd = { entry ->
                if (entry.isNotBlank()) {
                    LibraryContentStore.update(context) { it.copy(excludedSongs = it.excludedSongs + entry.trim()) }
                }
            },
            onRemove = { entry ->
                LibraryContentStore.update(context) { it.copy(excludedSongs = it.excludedSongs - entry) }
            },
            onDismiss = { activeSheet = null },
        )
        LcSheet.IMPORT_YOUTUBE -> PlaylistLinkImportSheet(
            title = "Import from YouTube Music",
            placeholder = "https://music.youtube.com/playlist?list=...",
            onImport = { url ->
                activeSheet = null
                vm.navigate(Destination.DOWNLOADS)
                vm.onDraftChange(url)
                vm.inspect()
            },
            onDismiss = { activeSheet = null },
        )
        LcSheet.IMPORT_SPOTIFY_APPLE -> PlaylistLinkImportSheet(
            title = "Import from Spotify / Apple Music",
            placeholder = "https://open.spotify.com/playlist/... or https://music.apple.com/...",
            onImport = { url ->
                activeSheet = null
                vm.navigate(Destination.DOWNLOADS)
                vm.onDraftChange(url)
                vm.inspect()
            },
            onDismiss = { activeSheet = null },
        )
        null -> Unit
    }
}

@Composable
private fun LcNavRow(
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
            LcIconBox(icon)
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
private fun LcIconBox(icon: ImageVector) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeSectionsSheet(
    visible: Set<String>,
    onToggle: (String) -> Unit,
    onShowAll: () -> Unit,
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
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Home sections", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onShowAll) { Text("Show all") }
            }
            ALL_HOME_SECTIONS.forEach { name ->
                Surface(
                    onClick = { onToggle(name) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(checked = name in visible, onCheckedChange = { onToggle(name) })
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExcludedSongsSheet(
    excluded: Set<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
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
            Text("Excluded Songs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Song title or artist to exclude") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = { onAdd(input); input = "" }, enabled = input.isNotBlank()) { Text("Add") }
            }
            if (excluded.isEmpty()) {
                Text("No excluded songs.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                excluded.sorted().forEach { item ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onRemove(item) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Restore")
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistLinkImportSheet(
    title: String,
    placeholder: String,
    onImport: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var url by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Playlist URL") },
                placeholder = { Text(placeholder) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onImport(url.trim()) },
                enabled = url.trim().startsWith("http"),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Inspect & Import Playlist")
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
