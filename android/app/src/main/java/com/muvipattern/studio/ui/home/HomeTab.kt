package com.muvipattern.studio.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.muvipattern.studio.JobStatus
import com.muvipattern.studio.ui.Destination
import com.muvipattern.studio.ui.theme.LiquidGlassPreset
import com.muvipattern.studio.ui.theme.LocalLiquidGlass
import com.muvipattern.studio.ui.theme.Studio
import com.muvipattern.studio.ui.theme.liquidGlassChrome
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muvipattern.studio.Job
import com.muvipattern.studio.core.layout.Page
import com.muvipattern.studio.ui.Format
import com.muvipattern.studio.ui.StudioViewModel
import com.muvipattern.studio.ui.TabHeader
import com.muvipattern.studio.ui.UiTags
import com.muvipattern.studio.ui.components.EmptyArt
import com.muvipattern.studio.ui.components.EmptyState
import com.muvipattern.studio.ui.components.FilterPill
import com.muvipattern.studio.ui.library.LibraryUi
import com.muvipattern.studio.ui.library.rememberBrowsed
import com.muvipattern.studio.ui.library.rememberMusicVideos
import com.muvipattern.studio.ui.library.rememberTotal
import com.muvipattern.studio.ui.media.EditBar
import com.muvipattern.studio.ui.media.EditPageButton
import com.muvipattern.studio.ui.media.rememberPageEditor
import com.muvipattern.studio.ui.theme.tabular
import java.util.Calendar

/**
 * Home's shelves: a few rows per shelf from the index (off the main thread), never the whole library; the shapes are HomeLogic's.
 * Null until the first read. The app shell keeps this read running while another tab shows, so Home opens already filled.
 */
@Composable
internal fun rememberHomeShelves(vm: StudioViewModel, ui: LibraryUi): State<HomeShelves?> {
    val snapshot by vm.lib.library.collectAsStateWithLifecycle()
    val kind = HomeKind.of(vm.prefs.homeFilter)
    val musicSpaces = vm.musicSpaceIds().toSet()
    return rememberBrowsed(ui.browse, Triple(kind, snapshot.collections, musicSpaces), null) { b -> HomeShelves.read(b, snapshot.collections, kind, System.currentTimeMillis(), musicSpaces) }
}

private fun greeting(hour: Int) = when (hour) { in 5..11 -> "Good morning"; in 12..17 -> "Good afternoon"; in 18..22 -> "Good evening"; else -> "Hello" }

/**
 * Home (full mode): the paste/search box, the All / Videos / Music / Photos chips, then the sections of the saved layout (Edit Home
 * changes which show and in what order), each hiding when empty. Videos, music and photos have equal weight; a new library shows one
 * friendly empty state under the box.
 */
@Composable
fun HomeTab(vm: StudioViewModel, ui: LibraryUi, contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    val snapshot by vm.lib.library.collectAsStateWithLifecycle()
    val jobs by vm.engine.jobs.collectAsStateWithLifecycle()
    val kind = HomeKind.of(vm.prefs.homeFilter)
    val read by rememberHomeShelves(vm, ui)
    val shelves = read ?: HomeShelves.EMPTY
    val total by rememberTotal(ui.browse)
    // a song's music video is a video: it shows under All and Videos, never Music or Photos
    val musicVideos by rememberMusicVideos(ui.browse, limit = if (kind == HomeKind.ALL || kind == HomeKind.VIDEOS) 500 else 0)
    val active by remember(jobs) { derivedStateOf { jobs.filter { it.status.active }.take(3) } }
    val activeCount by remember(jobs) { derivedStateOf { jobs.count { it.status.active } } }
    val greet = remember { greeting(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    val releaseCard = rememberReleaseCard(vm)
    // Until the first read finishes there is nothing to say yet: no empty state that the real shelves then replace.
    val loading = read == null || total == null || (snapshot.scanning && total == 0 && snapshot.scannedAt == null)
    val nothing = !loading && shelves.quick.isEmpty() && shelves.resume.isEmpty() && shelves.listening.isEmpty() && shelves.recent.isEmpty() &&
        shelves.recentMusic.isEmpty() && active.isEmpty() && musicVideos.isEmpty()
    val content = HomeContent(
        vm, ui, kind, shelves, active, activeCount, musicVideos, releaseCard,
        explainMixes = (kind == HomeKind.ALL || kind == HomeKind.MUSIC) && !loading && !nothing,
    )
    val editor = rememberPageEditor(Page.Home, vm.prefs)

    val listState = rememberLazyListState()
    val screenBackdrop = rememberLayerBackdrop()
    val headerPx = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val headerDp = with(LocalDensity.current) { headerPx.intValue.toDp() }
    Box(modifier.fillMaxSize()) {
        val isDark = Studio.colors.dark
        LazyColumn(
            Modifier.fillMaxSize().layerBackdrop(screenBackdrop).testTag(UiTags.HOME_LIST),
            state = listState,
            contentPadding = PaddingValues(top = headerDp, bottom = contentPadding.calculateBottomPadding()),
        ) {
            item("box", contentType = "box") { BigBox(vm, Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }
            item("bento", contentType = "bento") {
                val queuedCount = remember(jobs) { jobs.count { it.status.active } }
                val downloadingCount = remember(jobs) { jobs.count { it.status == JobStatus.DOWNLOADING } }
                val completedCount = remember(jobs) { jobs.count { it.status == JobStatus.COMPLETED } }
                BentoOverview(
                    activeCount = queuedCount,
                    downloadingCount = downloadingCount,
                    libraryCount = total ?: 0,
                    completedCount = completedCount,
                    onOpenDownloads = { vm.navigate(Destination.DOWNLOADS) },
                    onOpenLibrary = { vm.navigate(Destination.LIBRARY) },
                )
            }
            item("chips", contentType = "chips") {
                LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    items(HomeKind.entries, key = { it.wire }) { option ->
                        FilterPill(option.label, option == kind, { vm.prefs.chooseHomeFilter(option.wire) }, Modifier.testTag(UiTags.homeChip(option.wire)))
                    }
                }
            }
            editor.sections.forEach { pref -> homeSection(content, pref, editor.edit(pref)) }
            if (nothing) item("empty", contentType = "empty") {
                val (title, body) = when (kind) {
                    HomeKind.ALL -> "Nothing here yet" to "Paste a link above to download your first video, song or photo. Everything you save shows up here."
                    HomeKind.VIDEOS -> "No videos yet" to "Paste a video link above. Videos you save show up here, with Continue watching."
                    HomeKind.MUSIC -> "No music yet" to "Paste a song, album or playlist link above. Your music shows up here."
                    HomeKind.PHOTOS -> "No photos yet" to "Paste a link to a post or an image above. Photos you save show up here."
                }
                EmptyState(art = EmptyArt.LIBRARY, title = title, body = body, modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp).testTag(UiTags.HOME_EMPTY))
            }
        }
        // pinned over the list so scrolling content refracts through the glass header
        TabHeader(
            vm,
            greet,
            listState,
            Modifier.align(Alignment.TopCenter).onSizeChanged { headerPx.intValue = it.height }.testTag(UiTags.HOME_SCREEN),
            searchAfter = 0,
            backdrop = screenBackdrop,
            extra = {
                IconButton(
                    onClick = {
                        vm.prefs.chooseTheme(if (isDark) com.muvipattern.studio.ui.theme.ThemeMode.LIGHT else com.muvipattern.studio.ui.theme.ThemeMode.DARK)
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
                    )
                }
                EditPageButton(editor, "Home")
            },
        )
        if (editor.editing) Box(Modifier.align(Alignment.BottomCenter)) { EditBar(vm.prefs, editor) }
        ReviewSheet(vm)
    }
}

@Composable
private fun BentoOverview(
    activeCount: Int,
    downloadingCount: Int,
    libraryCount: Int,
    completedCount: Int,
    onOpenDownloads: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    val darkInk = Color(0xFF16141E)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BentoCard(
                title = "Active queue",
                count = "$activeCount items",
                bg = Studio.colors.bentoViolet,
                fg = Color.White,
                icon = Icons.Outlined.Download,
                onClick = onOpenDownloads,
                modifier = Modifier.weight(1f),
            )
            BentoCard(
                title = "In progress",
                count = "$downloadingCount active",
                bg = Studio.colors.bentoAmber,
                fg = darkInk,
                icon = Icons.Outlined.HourglassEmpty,
                onClick = onOpenDownloads,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BentoCard(
                title = "Library",
                count = "$libraryCount saved",
                bg = Studio.colors.bentoPink,
                fg = darkInk,
                icon = Icons.Outlined.VideoLibrary,
                onClick = onOpenLibrary,
                modifier = Modifier.weight(1f),
            )
            BentoCard(
                title = "Complete",
                count = "$completedCount done",
                bg = Studio.colors.bentoMint,
                fg = darkInk,
                icon = Icons.Outlined.CheckCircle,
                onClick = onOpenDownloads,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BentoCard(
    title: String,
    count: String,
    bg: Color,
    fg: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glassOn = LocalLiquidGlass.current
    val cardShape = RoundedCornerShape(22.dp)
    val glassMod = if (glassOn) {
        Modifier.liquidGlassChrome(
            shape = cardShape,
            preset = LiquidGlassPreset.Card,
            tint = bg,
            isDark = Studio.colors.dark,
        )
    } else Modifier
    Surface(
        shape = cardShape,
        color = if (glassOn) Color.Transparent else bg,
        modifier = modifier.clip(cardShape).then(glassMod).clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(color = fg.copy(alpha = 0.14f), shape = CircleShape, modifier = Modifier.size(32.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(17.dp))
                        }
                    }
                }
                Text(title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(count, color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge.tabular())
        }
    }
}

/** An active transfer: title, a progress bar and what it is doing. Tapping opens Downloads on it. */
@Composable
internal fun DownloadingRow(job: Job, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "Open in Downloads", onClick = onClick).heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("home-download-${job.id}"),
    ) {
        Text(job.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.size(6.dp))
        val progress = (job.percent / 100f).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { progress }, modifier = Modifier.fillMaxWidth().heightIn(min = 4.dp).semantics { contentDescription = "Downloaded ${(progress * 100).toInt()} percent" },
            drawStopIndicator = {},
        )
        Text(
            listOfNotNull(job.phase ?: job.status.wire.replaceFirstChar { it.uppercase() }, "${job.percent.toInt()}%", job.speed?.takeIf { it > 0 }?.let { Format.speed(it) }).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall.tabular(), color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp),
        )
    }
}
