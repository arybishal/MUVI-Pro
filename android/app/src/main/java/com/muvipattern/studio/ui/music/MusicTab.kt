package com.muvipattern.studio.ui.music

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AddToQueue
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.muvipattern.studio.DownloadOptions
import com.muvipattern.studio.FormatRequest
import com.muvipattern.studio.InspectResult
import com.muvipattern.studio.ItemQuery
import com.muvipattern.studio.LibraryItem
import com.muvipattern.studio.LibraryItemKind
import com.muvipattern.studio.LyricsLookup
import com.muvipattern.studio.YouTubeMusicStream
import com.muvipattern.studio.YtMusicTrack
import com.muvipattern.studio.core.lyrics.LyricsQuery
import com.muvipattern.studio.ui.library.artModel
import kotlinx.coroutines.launch
import com.muvipattern.studio.ui.Destination
import com.muvipattern.studio.ui.Format
import com.muvipattern.studio.ui.StudioViewModel
import com.muvipattern.studio.ui.TabActions
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.muvipattern.studio.ui.components.FilterPill
import com.muvipattern.studio.ui.components.LiquidGlassIconButton
import com.muvipattern.studio.ui.components.LiquidGlassSurface
import com.muvipattern.studio.ui.components.MediaThumb
import com.muvipattern.studio.ui.library.ArtTile
import com.muvipattern.studio.ui.library.LibraryViews
import com.muvipattern.studio.ui.library.artModel
import com.muvipattern.studio.ui.library.rememberArtworkColor
import com.muvipattern.studio.ui.player.FluidPlayerBackground
import com.muvipattern.studio.ui.player.LastWaveMainControls
import com.muvipattern.studio.ui.player.LastWaveModeButton
import com.muvipattern.studio.ui.player.PlayerUi
import com.muvipattern.studio.ui.player.WavySeekBar
import com.muvipattern.studio.ui.player.rememberArt
import com.muvipattern.studio.ui.theme.LiquidGlassPreset
import com.muvipattern.studio.ui.theme.LocalBackdrop
import com.muvipattern.studio.ui.theme.LocalPlayerBackdrop
import com.muvipattern.studio.ui.theme.Motion
import com.muvipattern.studio.ui.theme.Studio
import com.muvipattern.studio.ui.theme.liquidGlassChrome
import com.muvipattern.studio.ui.theme.spring
import com.muvipattern.studio.ui.theme.tabular
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private enum class MusicSection(val label: String) {
    HOME("Feed"),
    STATS("Stats"),
    SONGS("Library"),
    LYRICS("Lyrics"),
    AUDIO_FX("AutoEQ"),
    DISCOVER("Discover"),
}

private val FEED_MOOD_CATEGORIES = listOf(
    "All",
    "Podcasts",
    "Workout",
    "Energize",
    "Feel good",
    "Relax",
    "Party",
    "Commute",
    "Romance",
    "Sad",
    "Focus",
    "Sleep",
)

private fun shelvesForMood(mood: String): List<Pair<String, String>> = when (mood) {
    "Romance" -> listOf("Sweethearts & romance" to "romantic love songs hits", "Hopeless romantic" to "soft rock acoustic love ballads")
    "Workout" -> listOf("Beast Mode Workout" to "high energy workout gym hits", "Cardio & Running" to "upbeat running cardio mix")
    "Energize" -> listOf("Pure Energy Boost" to "energetic pop dance hits", "Morning Kickstart" to "feel good upbeat morning music")
    "Feel good" -> listOf("Feel Good Classics" to "happy feel good hits", "Sunshine Indie" to "upbeat indie pop feel good")
    "Relax" -> listOf("Acoustic Chill" to "chill acoustic relaxing songs", "Evening Unwind" to "calm ambient lofi chill")
    "Party" -> listOf("Weekend Party Mix" to "party dance club hits", "Dancefloor Anthems" to "electronic dance party hits")
    "Commute" -> listOf("Highway Drive" to "road trip driving hits", "Daily Commute" to "popular hits mix 2025")
    "Sad" -> listOf("Late Night Melancholy" to "sad emotional songs", "Heartbreak Ballads" to "sad acoustic piano ballads")
    "Focus" -> listOf("Deep Focus" to "instrumental study focus music", "Lo-Fi Study Beats" to "lofi hip hop study beats")
    "Sleep" -> listOf("Deep Sleep Ambient" to "ambient sleep relaxing music", "Rain & Piano Dreams" to "soft piano sleep music")
    "Podcasts" -> listOf("Trending Podcasts" to "popular podcast episodes", "Tech & Culture" to "technology science podcast")
    else -> listOf("Quick Picks Radio" to "trending music hits 2025", "Sweethearts & romance" to "romantic hits")
}

private val MOOD_PICKS = listOf(
    "Focus & Study",
    "Chill Vibes",
    "Workout Energy",
    "Lo-Fi Beats",
    "Top Hits",
    "Late Night Drive",
    "Acoustic",
    "Electronic",
)

private data class SongStat(val id: String, val title: String, val artist: String, val plays: Int)

private class MusicStatsStore(context: Context) {
    private val prefs = context.getSharedPreferences("muvi_music_stats", Context.MODE_PRIVATE)

    fun recordPlay(id: String, title: String, artist: String) {
        if (id.isBlank() || title.isBlank()) return
        val totalPlays = prefs.getInt("total_plays", 0) + 1
        val map = loadMap().toMutableMap()
        val prev = map[id]
        map[id] = SongStat(id, title, artist, (prev?.plays ?: 0) + 1)
        val arr = JSONArray()
        map.values.sortedByDescending { it.plays }.take(50).forEach { s ->
            arr.put(JSONObject().put("id", s.id).put("title", s.title).put("artist", s.artist).put("plays", s.plays))
        }
        prefs.edit()
            .putInt("total_plays", totalPlays)
            .putString("songs", arr.toString())
            .apply()
    }

    fun totalPlays(): Int = prefs.getInt("total_plays", 0)

    fun topSongs(): List<SongStat> = loadMap().values.sortedByDescending { it.plays }

    private fun loadMap(): Map<String, SongStat> {
        val raw = prefs.getString("songs", null) ?: return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            buildMap {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val s = SongStat(o.optString("id"), o.optString("title"), o.optString("artist"), o.optInt("plays"))
                    if (s.id.isNotBlank()) put(s.id, s)
                }
            }
        }.getOrDefault(emptyMap())
    }
}

@Composable
fun MusicTab(vm: StudioViewModel, bottomPadding: PaddingValues) {
    val context = LocalContext.current
    val stats = remember { MusicStatsStore(context) }
    var section by rememberSaveable { mutableStateOf(MusicSection.HOME) }

    val ui by vm.player.ui.collectAsStateWithLifecycle()
    val position by vm.player.position.collectAsStateWithLifecycle()
    val eq by vm.player.equalizer.collectAsStateWithLifecycle()
    val sleep by vm.player.sleepTimer.collectAsStateWithLifecycle()
    val settings by vm.engine.settings.collectAsStateWithLifecycle()
    val librarySnapshot by vm.lib.library.collectAsStateWithLifecycle()

    // Record plays when current track changes
    var lastRecordedId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(ui.current?.id) {
        val cur = ui.current ?: return@LaunchedEffect
        if (cur.id != lastRecordedId && !cur.video) {
            lastRecordedId = cur.id
            stats.recordPlay(cur.id, cur.title, cur.artist.orEmpty())
        }
    }

    val lcInitial = remember(context) { com.muvipattern.studio.music.services.LibraryContentStore.init(context) }
    val lcState by com.muvipattern.studio.music.services.LibraryContentStore.state.collectAsStateWithLifecycle(initialValue = lcInitial)

    val rawSongs by produceState(emptyList<LibraryItem>(), librarySnapshot.scannedAt, librarySnapshot.collections) {
        value = withContext(Dispatchers.IO) {
            runCatching { vm.lib.browse.top(ItemQuery(kinds = setOf(LibraryItemKind.AUDIO)), 500) }.getOrDefault(emptyList())
        }
    }
    val songs = remember(rawSongs, lcState.excludedSongs) {
        if (lcState.excludedSongs.isEmpty()) rawSongs
        else rawSongs.filter { item ->
            val t = item.title.lowercase()
            val a = item.artist?.lowercase().orEmpty()
            lcState.excludedSongs.none { ex ->
                val q = ex.lowercase()
                t.contains(q) || a.contains(q)
            }
        }
    }

    val isDark = Studio.colors.dark
    val headerBackdrop = rememberLayerBackdrop()

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Content layer captured into headerBackdrop so scrolling passes underneath the floating Liquid Glass header
        Column(Modifier.fillMaxSize().layerBackdrop(headerBackdrop)) {
            Spacer(Modifier.height(122.dp))
            when (section) {
                MusicSection.HOME -> MusicHomeView(
                    vm = vm,
                    songs = songs,
                    currentId = ui.current?.id,
                    onOpenSongs = { section = MusicSection.SONGS },
                    onOpenDiscover = { section = MusicSection.DISCOVER },
                    onOpenFx = { section = MusicSection.AUDIO_FX },
                    onOpenPlayer = { vm.fullPlayer = true },
                    bottomPadding = bottomPadding,
                )
                MusicSection.SONGS -> SongsLibraryView(
                    vm = vm,
                    songs = songs,
                    currentId = ui.current?.id,
                    bottomPadding = bottomPadding,
                )
                MusicSection.DISCOVER -> DiscoverMusicView(
                    vm = vm,
                    onOpenPlayer = { vm.fullPlayer = true },
                    bottomPadding = bottomPadding,
                )
                MusicSection.LYRICS -> SyncedLyricsView(
                    vm = vm,
                    ui = ui,
                    positionMs = position.positionMs,
                    durationMs = position.durationMs,
                    bottomPadding = bottomPadding,
                )
                MusicSection.AUDIO_FX -> AudioFxView(
                    vm = vm,
                    eq = eq,
                    speed = ui.speed,
                    normalize = settings.library.normalize,
                    sleepActive = sleep.active,
                    sleepEndOfTrack = sleep.endOfTrack,
                    sleepRemainingMs = sleep.remainingMs,
                    bottomPadding = bottomPadding,
                )
                MusicSection.STATS -> ListeningStatsView(
                    stats = stats,
                    songs = songs,
                    onPlaySong = { id ->
                        val idx = songs.indexOfFirst { it.id == id }
                        if (idx >= 0) vm.play(songs, idx) else vm.say("Song not in library.")
                    },
                    bottomPadding = bottomPadding,
                )
            }
        }

        // Floating LastWave Liquid Glass Header (28dp rounded bottom corners + unified pill track)
        val headerShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .liquidGlassChrome(
                    shape = headerShape,
                    preset = LiquidGlassPreset.Overlay,
                    backdrop = headerBackdrop,
                    tint = MaterialTheme.colorScheme.surfaceContainerLow,
                    isDark = isDark,
                )
                .padding(top = 6.dp, bottom = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Music",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                LiquidGlassIconButton(
                    onClick = { section = MusicSection.DISCOVER },
                    size = 38.dp,
                    backdrop = headerBackdrop,
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = "Search YouTube Music", modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(6.dp))
                TabActions(vm)
            }

            Surface(
                shape = RoundedCornerShape(100),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(MusicSection.entries) { item ->
                        val selected = section == item
                        val tabIcon = when (item) {
                            MusicSection.HOME -> Icons.Rounded.Home
                            MusicSection.STATS -> Icons.Rounded.BarChart
                            MusicSection.SONGS -> Icons.AutoMirrored.Outlined.QueueMusic
                            MusicSection.LYRICS -> Icons.Rounded.Lyrics
                            MusicSection.AUDIO_FX -> Icons.Outlined.GraphicEq
                            MusicSection.DISCOVER -> Icons.Outlined.Explore
                        }
                        Surface(
                            onClick = { section = item },
                            shape = RoundedCornerShape(100),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    tabIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    item.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicHomeView(
    vm: StudioViewModel,
    songs: List<LibraryItem>,
    currentId: String?,
    onOpenSongs: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenFx: () -> Unit,
    onOpenPlayer: () -> Unit,
    bottomPadding: PaddingValues,
) {
    val isDark = Studio.colors.dark
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lcInitial = remember(context) { com.muvipattern.studio.music.services.LibraryContentStore.init(context) }
    val lcState by com.muvipattern.studio.music.services.LibraryContentStore.state.collectAsStateWithLifecycle(initialValue = lcInitial)
    var selectedMood by rememberSaveable { mutableStateOf("All") }
    val moodCategories = remember(lcState.showPodcasts) {
        if (lcState.showPodcasts) FEED_MOOD_CATEGORIES else FEED_MOOD_CATEGORIES.filterNot { it == "Podcasts" }
    }
    var shelfData by remember { mutableStateOf<Map<String, List<YtMusicTrack>>>(emptyMap()) }
    var loadingMood by remember { mutableStateOf(false) }
    var streamingTrackId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedMood) {
        val shelves = shelvesForMood(selectedMood)
        val missing = shelves.filter { shelfData[it.first].isNullOrEmpty() }
        if (missing.isNotEmpty()) {
            loadingMood = true
            val loaded = withContext(Dispatchers.IO) {
                missing.associate { (title, query) ->
                    title to runCatching {
                        YouTubeMusicStream.search(query, limit = 12, ensureInit = vm.engine::ensureEngineReady)
                    }.getOrDefault(emptyList())
                }
            }
            shelfData = shelfData + loaded
            loadingMood = false
        }
    }

    fun streamFeedTrack(track: YtMusicTrack) {
        streamingTrackId = track.id
        scope.launch {
            val url = withContext(Dispatchers.IO) {
                runCatching { YouTubeMusicStream.resolveAudioStreamUrl(track.url, vm.engine::ensureEngineReady) }.getOrNull()
            }
            streamingTrackId = null
            if (!url.isNullOrBlank()) {
                vm.player.playStream(
                    id = "ytm:${track.id}",
                    streamUrl = url,
                    title = track.title,
                    artist = track.artist,
                    artworkUrl = track.thumbnail,
                    durationMs = track.durationSec?.let { (it * 1000.0).toLong() },
                )
                onOpenPlayer()
            } else {
                vm.say("Could not stream \"${track.title}\".")
            }
        }
    }

    val cal = remember { java.util.Calendar.getInstance() }
    val greeting = remember(cal) {
        when (cal.get(java.util.Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val dateLine = remember(cal) {
        java.text.SimpleDateFormat("EEEE, MMMM d", java.util.Locale.getDefault())
            .format(cal.time)
            .uppercase(java.util.Locale.getDefault())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 24.dp + bottomPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // LastWave Mood Category Pill Bar (All, Podcasts, Workout, Energize, Feel good, Relax, Party, Commute, Romance, Sad, Focus, Sleep)
        item {
            Surface(
                shape = RoundedCornerShape(100),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(moodCategories) { mood ->
                        val active = selectedMood == mood
                        Surface(
                            onClick = { selectedMood = mood },
                            shape = RoundedCornerShape(100),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        ) {
                            Text(
                                mood,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // Mood / Discover Shelves (Sweethearts & romance, Hopeless romantic, etc.)
        val activeShelves = shelvesForMood(selectedMood)
        items(activeShelves, key = { it.first }) { (shelfTitle, _) ->
            val tracks = shelfData[shelfTitle].orEmpty()
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = if (isDark) null else BorderStroke(1.dp, Studio.colors.separator),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        shelfTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    if (tracks.isEmpty() && loadingMood) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Loading $shelfTitle...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else if (tracks.isEmpty()) {
                        Text(
                            "Tap to search YouTube Music for $shelfTitle",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).clickable { onOpenDiscover() },
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(tracks, key = { it.id }) { track ->
                                Column(
                                    modifier = Modifier
                                        .width(136.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { streamFeedTrack(track) },
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(136.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                    ) {
                                        ArtTile(
                                            model = track.thumbnail,
                                            seed = track.title,
                                            kind = LibraryItemKind.AUDIO,
                                            modifier = Modifier.fillMaxSize(),
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.45f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (streamingTrackId == track.id) {
                                                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = Color.White)
                                            } else {
                                                Icon(
                                                    Icons.Rounded.PlayCircle,
                                                    contentDescription = "Play",
                                                    tint = Color.White.copy(alpha = 0.9f),
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        track.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val artistText = track.artist.orEmpty()
                                    if (artistText.isNotBlank()) {
                                        Text(
                                            artistText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Greeting + Uppercase Date (exact LastWave Home style)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    greeting,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    dateLine,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // LastWave "MADE FOR YOU / Infinite Radio" Hero Card
        item {
            val heroArt = songs.firstOrNull()?.art
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = if (isDark) null else BorderStroke(1.dp, Studio.colors.separator),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable {
                    if (songs.isNotEmpty()) {
                        vm.player.setShuffle(true)
                        vm.play(songs, 0)
                        onOpenPlayer()
                    } else {
                        onOpenDiscover()
                    }
                },
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (heroArt != null) {
                        MediaThumb(
                            primary = heroArt,
                            audio = true,
                            modifier = Modifier.matchParentSize().graphicsLayer { alpha = if (isDark) 0.28f else 0.22f },
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f),
                                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    "MADE FOR YOU",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                )
                            }
                        }
                        Text(
                            "Infinite Radio",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            if (songs.isNotEmpty()) "An endless station shaped by your ${songs.size} saved tracks"
                            else "Discover and save music to build your personal station",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = {
                                if (songs.isNotEmpty()) {
                                    vm.player.setShuffle(true)
                                    vm.play(songs, 0)
                                    onOpenPlayer()
                                } else {
                                    onOpenDiscover()
                                }
                            },
                            shape = RoundedCornerShape(100),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (songs.isNotEmpty()) "Play" else "Explore", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // LastWave "Quick access" container with double-framed squircle tiles
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Quick access", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickAccessTile(
                            title = "Saved Songs",
                            subtitle = "${songs.size} tracks",
                            icon = Icons.Filled.Favorite,
                            startColor = Color(0xFF4F8CA8),
                            endColor = Color(0xFF9AC2D5),
                            onClick = onOpenSongs,
                            modifier = Modifier.weight(1f),
                        )
                        QuickAccessTile(
                            title = "Discover",
                            subtitle = "Made for you",
                            icon = Icons.Outlined.Explore,
                            startColor = Color(0xFF7B61FF),
                            endColor = Color(0xFFC5B8FF),
                            onClick = onOpenDiscover,
                            modifier = Modifier.weight(1f),
                        )
                        QuickAccessTile(
                            title = "AutoEQ",
                            subtitle = "Sound & FX",
                            icon = Icons.Filled.GraphicEq,
                            startColor = Color(0xFF4A7C6F),
                            endColor = Color(0xFFA7C9BE),
                            onClick = onOpenFx,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // LastWave "Quick picks" Track List
        if (songs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Quick picks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        vm.play(songs, 0)
                        onOpenPlayer()
                    }) {
                        Text("Play all")
                    }
                }
            }
            itemsIndexed(songs.take(12), key = { _, it -> "pick_${it.id}" }) { index, song ->
                val isPlaying = song.id == currentId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            vm.play(songs, index)
                            onOpenPlayer()
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ArtTile(
                        model = song.artModel(),
                        seed = song.title,
                        kind = LibraryItemKind.AUDIO,
                        modifier = Modifier.size(52.dp),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            song.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            song.artist?.takeIf { it.isNotBlank() } ?: "Unknown artist",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (isPlaying) {
                        Icon(
                            Icons.Filled.GraphicEq,
                            contentDescription = "Playing",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    startColor: Color,
    endColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(endColor.copy(alpha = 0.28f))
                .padding(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(endColor.copy(alpha = 0.72f), startColor.copy(alpha = 0.94f)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = Color(0xFF101218),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun NowPlayingView(
    vm: StudioViewModel,
    ui: PlayerUi,
    positionMs: Long,
    durationMs: Long,
    songs: List<LibraryItem>,
    sleepActive: Boolean,
    sleepEndOfTrack: Boolean,
    sleepRemainingMs: Long,
    onOpenFx: () -> Unit,
    onOpenLyrics: () -> Unit,
    bottomPadding: PaddingValues,
) {
    val context = LocalContext.current
    val cur = ui.current
    val isDark = Studio.colors.dark

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 24.dp + bottomPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (cur == null) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .aspectRatio(1f)
                            .shadow(16.dp, RoundedCornerShape(28.dp))
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.surfaceContainerHigh,
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                        )
                    }
                    Text(
                        "Ready to Play",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (songs.isNotEmpty()) "${songs.size} tracks ready · Equalizer, Synced Lyrics & Liquid Glass"
                        else "Download or import music to play with Equalizer, Synced Lyrics, and Automix.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (songs.isNotEmpty()) {
                            LiquidGlassSurface(
                                onClick = { vm.play(songs, 0) },
                                shape = RoundedCornerShape(100),
                                preset = LiquidGlassPreset.FloatingControls,
                                tint = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.height(50.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 22.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(22.dp))
                                    Text("Play All (${songs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            LiquidGlassSurface(
                                onClick = {
                                    vm.player.setShuffle(true)
                                    vm.play(songs, 0)
                                },
                                shape = CircleShape,
                                preset = LiquidGlassPreset.PlayerControls,
                                tint = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(50.dp),
                            ) {
                                Icon(Icons.Outlined.Shuffle, contentDescription = "Shuffle all", modifier = Modifier.size(22.dp))
                            }
                        } else {
                            LiquidGlassSurface(
                                onClick = { vm.navigate(Destination.SEARCH) },
                                shape = RoundedCornerShape(100),
                                preset = LiquidGlassPreset.FloatingControls,
                                tint = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.height(50.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 22.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Outlined.Search, null, modifier = Modifier.size(20.dp))
                                    Text("Search Music", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                val art = rememberArt(vm, cur)
                val waveAccent = rememberArtworkColor(art, MaterialTheme.colorScheme.primary)
                val artScale by animateFloatAsState(
                    targetValue = if (ui.playing) 1f else 0.92f,
                    animationSpec = Motion.snappy.spring(),
                    label = "musicTabArtScale",
                )

                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Hero Artwork (uses resolved rememberArt + ArtTile, scales smoothly when playing vs paused)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.46f)
                            .aspectRatio(1f)
                            .graphicsLayer { scaleX = artScale; scaleY = artScale }
                            .shadow(16.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { vm.fullPlayer = true },
                    ) {
                        ArtTile(
                            model = art,
                            seed = cur.title,
                            kind = LibraryItemKind.AUDIO,
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(24.dp),
                        )
                    }

                    // Track Metadata + Expand to Full Player
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                cur.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = if (ui.playing) Modifier.basicMarquee() else Modifier,
                            )
                            Text(
                                cur.artist?.takeIf { it.isNotBlank() } ?: "Unknown artist",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { vm.fullPlayer = true }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Outlined.Fullscreen, contentDescription = "Open full player")
                        }
                    }

                    // LastWave-Native Rolling Wavy Seekbar
                    WavySeekBar(
                        vm = vm,
                        isPlaying = ui.playing,
                        accentColor = waveAccent,
                    )

                    // LastWave-Native Liquid Glass Main Controls (Prev + Pill Play/Pause + Next)
                    LastWaveMainControls(
                        vm = vm,
                        state = ui,
                        isDark = isDark,
                    )

                    // Liquid Glass Mode & Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LastWaveModeButton(
                            active = ui.shuffle,
                            description = "Shuffle",
                            icon = Icons.Filled.Shuffle,
                            onClick = { vm.player.setShuffle(!ui.shuffle) },
                            isDark = isDark,
                        )
                        LastWaveModeButton(
                            active = false,
                            description = "Lyrics",
                            icon = Icons.Outlined.Lyrics,
                            onClick = onOpenLyrics,
                            isDark = isDark,
                        )
                        LastWaveModeButton(
                            active = sleepActive,
                            description = if (sleepActive) (if (sleepEndOfTrack) "End of track" else "${(sleepRemainingMs / 60_000L) + 1}m") else "EQ & FX",
                            icon = Icons.Filled.GraphicEq,
                            onClick = onOpenFx,
                            isDark = isDark,
                        )
                        LastWaveModeButton(
                            active = false,
                            description = "Share",
                            icon = Icons.Outlined.Share,
                            onClick = {
                                val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, "${cur.title}${cur.artist?.let { " - $it" }.orEmpty()}")
                                context.startActivity(Intent.createChooser(send, "Share track").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            },
                            isDark = isDark,
                        )
                        LastWaveModeButton(
                            active = ui.repeat != Player.REPEAT_MODE_OFF,
                            description = "Repeat",
                            icon = if (ui.repeat == Player.REPEAT_MODE_ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                            onClick = {
                                val next = when (ui.repeat) {
                                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                                    Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                                    else -> Player.REPEAT_MODE_OFF
                                }
                                vm.player.setRepeat(next)
                            },
                            isDark = isDark,
                        )
                    }
                }
            }

            // Up Next Queue
            if (ui.queue.size > 1) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Up Next (${ui.queue.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = { vm.player.clearUpcoming() }) { Text("Clear upcoming") }
                    }
                }
                itemsIndexed(ui.queue, key = { idx, item -> "${idx}_${item.id}" }) { index, entry ->
                    val current = index == ui.index
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { vm.player.skipTo(index) },
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            ArtTile(
                                model = entry.art?.let(android.net.Uri::parse),
                                seed = entry.title,
                                kind = LibraryItemKind.AUDIO,
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(10.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = if (current) FontWeight.Bold else FontWeight.Medium)
                                Text(entry.artist ?: "Audio", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            if (!current) {
                                IconButton(onClick = { vm.player.removeAt(index) }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Remove from queue", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongsLibraryView(
    vm: StudioViewModel,
    songs: List<LibraryItem>,
    currentId: String?,
    bottomPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (songs.isNotEmpty()) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { vm.play(songs, 0) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play All")
                    }
                    FilledTonalButton(
                        onClick = {
                            vm.play(songs.shuffled(), 0)
                            vm.player.setShuffle(true)
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.Shuffle, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Shuffle")
                    }
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No songs in library yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Download songs or playlists in Downloads or Search, and they will appear here ready for playback.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        itemsIndexed(songs, key = { _, s -> s.id }) { index, song ->
            val playing = song.id == currentId
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (playing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = if (Studio.colors.dark || playing) null else BorderStroke(1.dp, Studio.colors.separator),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { vm.play(songs, index) },
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    ArtTile(
                        model = song.artModel(),
                        seed = song.title,
                        kind = LibraryItemKind.AUDIO,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = if (playing) FontWeight.Bold else FontWeight.Medium)
                        Text(
                            listOfNotNull(song.artist?.takeIf { it.isNotBlank() }, Format.duration(song.duration)).joinToString(" · ").ifBlank { "Audio" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    IconButton(onClick = { vm.player.addToQueue(listOf(song.id)); vm.say("Added to queue") }) {
                        Icon(Icons.Outlined.AddToQueue, contentDescription = "Add to queue")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscoverMusicView(
    vm: StudioViewModel,
    onOpenPlayer: () -> Unit,
    bottomPadding: PaddingValues,
) {
    val scope = rememberCoroutineScope()
    val ui by vm.player.ui.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var activeSeed by rememberSaveable { mutableStateOf("Top Hits 2025") }
    var searching by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<YtMusicTrack>>(emptyList()) }
    var loadingTrackId by remember { mutableStateOf<String?>(null) }
    var downloadingTrackId by remember { mutableStateOf<String?>(null) }

    fun runSearch(q: String) {
        val trimmed = q.trim()
        if (trimmed.isBlank()) return
        activeSeed = trimmed
        searching = true
        errorMsg = null
        scope.launch {
            val found = withContext(Dispatchers.IO) {
                runCatching { YouTubeMusicStream.search(trimmed, limit = 20, ensureInit = vm.engine::ensureEngineReady) }
            }
            searching = false
            found.onSuccess { list ->
                results = list
                if (list.isEmpty()) errorMsg = "No tracks found for \"$trimmed\"."
            }.onFailure { err ->
                errorMsg = err.message ?: "Could not search YouTube Music."
            }
        }
    }

    // Auto-load fresh recommendations on first open (just like LastWave DiscoverScreen)
    LaunchedEffect(Unit) {
        if (results.isEmpty() && !searching) {
            runSearch(activeSeed)
        }
    }

    fun streamTrack(track: YtMusicTrack) {
        loadingTrackId = track.id
        scope.launch {
            val streamUrl = withContext(Dispatchers.IO) {
                runCatching { YouTubeMusicStream.resolveAudioStreamUrl(track.url, vm.engine::ensureEngineReady) }.getOrNull()
            }
            loadingTrackId = null
            if (!streamUrl.isNullOrBlank()) {
                vm.player.playStream(
                    id = "ytm:${track.id}",
                    streamUrl = streamUrl,
                    title = track.title,
                    artist = track.artist,
                    artworkUrl = track.thumbnail,
                    durationMs = track.durationSec?.let { (it * 1000.0).toLong() },
                )
                onOpenPlayer()
            } else {
                vm.say("Could not stream \"${track.title}\".")
            }
        }
    }

    fun downloadTrack(track: YtMusicTrack) {
        downloadingTrackId = track.id
        vm.say("Queueing \"${track.title}\" for offline download...")
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching { vm.engine.inspect(track.url, "ytm-dl-${track.id}") }.getOrNull()
            }
            downloadingTrackId = null
            if (res is InspectResult.Media) {
                val apState = com.muvipattern.studio.music.services.AudioPlaybackStore.init(vm.getApplication<android.app.Application>())
                val dlFormat = com.muvipattern.studio.music.services.AudioPlaybackStore.resolveDownloadFormatRequest()
                vm.engine.enqueue(
                    media = res.media,
                    format = dlFormat,
                    options = DownloadOptions(
                        embedThumbnail = true,
                        embedMetadata = true,
                        subtitles = com.muvipattern.studio.SubtitleOptions(enabled = apState.downloadSyncedLyrics),
                    ),
                    space = vm.targetSpace(res.media.url, res.media.uploader),
                )
                vm.say("Downloading \"${track.title}\" (${dlFormat.target.uppercase()})")
            } else {
                vm.say("Could not queue \"${track.title}\" for offline download.")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        // LastWave Discover Subheader: "Discover" + "Discover fresh tracks" + Shuffle button
        item(key = "discover_head") {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Discover", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Discover fresh tracks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LiquidGlassIconButton(
                        onClick = {
                            val nextMood = MOOD_PICKS.filter { !it.equals(activeSeed, ignoreCase = true) }.random()
                            query = ""
                            runSearch(nextMood)
                        },
                        size = 40.dp,
                    ) {
                        Icon(Icons.Outlined.Shuffle, contentDescription = "Shuffle Recommendations", modifier = Modifier.size(20.dp))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search YouTube Music...") },
                        singleLine = true,
                        shape = RoundedCornerShape(100),
                        modifier = Modifier.weight(1f),
                    )
                    LiquidGlassIconButton(
                        onClick = { if (query.isNotBlank()) runSearch(query) },
                        enabled = query.isNotBlank() && !searching,
                        size = 48.dp,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search", modifier = Modifier.size(22.dp))
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MOOD_PICKS) { mood ->
                        FilterChip(
                            selected = activeSeed.equals(mood, ignoreCase = true),
                            onClick = {
                                query = mood
                                runSearch(mood)
                            },
                            label = { Text(mood) },
                            shape = RoundedCornerShape(100),
                        )
                    }
                }
            }
        }

        if (searching && results.isEmpty()) {
            // LastWave 10-card grouped shimmer skeleton
            items(10, key = { "skel_$it" }) { idx ->
                val shape = when (idx) {
                    0 -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                    9 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                    else -> RoundedCornerShape(4.dp)
                }
                Surface(
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.fillMaxWidth(0.62f).height(15.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
                            Box(Modifier.fillMaxWidth(0.38f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)))
                        }
                    }
                }
            }
        } else if (errorMsg != null && results.isEmpty()) {
            item(key = "discover_err") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Couldn't load tracks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { runSearch(activeSeed) }) { Text("Retry") }
                }
            }
        } else {
            itemsIndexed(results, key = { idx, t -> "${t.id}_$idx" }) { idx, track ->
                val shape = when {
                    results.size == 1 -> RoundedCornerShape(20.dp)
                    idx == 0 -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                    idx == results.lastIndex -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                    else -> RoundedCornerShape(4.dp)
                }
                val isPlayingThis = ui.current?.id == "ytm:${track.id}"
                val streaming = loadingTrackId == track.id
                val downloading = downloadingTrackId == track.id

                Surface(
                    shape = shape,
                    color = if (isPlayingThis) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable(enabled = !streaming) { streamTrack(track) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(52.dp)) {
                            ArtTile(
                                model = track.thumbnail?.let(android.net.Uri::parse),
                                seed = track.title,
                                kind = LibraryItemKind.AUDIO,
                                modifier = Modifier.fillMaxSize(),
                                shape = RoundedCornerShape(12.dp),
                            )
                            if (isPlayingThis) {
                                Box(
                                    Modifier.align(Alignment.BottomEnd).padding(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(3.dp),
                                ) {
                                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                track.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isPlayingThis) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isPlayingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                listOfNotNull(track.artist, track.durationSec?.let { Format.duration(it) }).joinToString(" · ").ifBlank { "YouTube Music" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (streaming) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else if (downloading) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(onClick = { downloadTrack(track) }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Outlined.Download, contentDescription = "Download offline", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncedLyricsView(
    vm: StudioViewModel,
    ui: PlayerUi,
    positionMs: Long,
    durationMs: Long,
    bottomPadding: PaddingValues,
) {
    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current
    val audioPrefs by com.muvipattern.studio.music.services.AudioPlaybackStore.state.collectAsStateWithLifecycle()
    androidx.compose.runtime.DisposableEffect(audioPrefs.keepScreenAwakeOnLyrics) {
        if (audioPrefs.keepScreenAwakeOnLyrics) view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    val cur = ui.current
    val lyricsState by produceState<Pair<Boolean, List<Pair<Long?, String>>>>(true to emptyList(), cur?.id) {
        value = true to emptyList()
        if (cur == null) {
            value = false to emptyList()
            return@produceState
        }
        // 1. Check local embedded / .lrc sidecar lyrics first
        val local = withContext(Dispatchers.IO) { runCatching { vm.lib.lyrics(cur.id) }.getOrNull() }
        if (local != null && local.lines.isNotEmpty()) {
            value = false to local.lines.map { it.timeMs to it.text }.filter { it.second.isNotBlank() }
            return@produceState
        }
        // 2. Query LRCLIB (with primary-artist fallback when multiple artists are listed)
        val raw = withContext(Dispatchers.IO) {
            val durSec = (durationMs / 1000.0).takeIf { it > 0.0 }
            val fullArtist = cur.artist?.takeIf { it.isNotBlank() } ?: cur.title
            val primary = LyricsLookup.search(LyricsQuery(title = cur.title, artist = fullArtist, duration = durSec)).text
            if (!primary.isNullOrBlank()) primary else {
                val firstArtist = fullArtist.substringBefore(',').substringBefore('&').trim()
                if (firstArtist.isNotBlank() && firstArtist != fullArtist) {
                    LyricsLookup.search(LyricsQuery(title = cur.title, artist = firstArtist, duration = durSec)).text
                } else null
            }
        }
        if (raw.isNullOrBlank()) {
            value = false to emptyList()
        } else {
            val lrcRegex = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?](.*)""")
            val parsed = raw.lines().mapNotNull { line ->
                val m = lrcRegex.find(line)
                if (m != null) {
                    val min = m.groupValues[1].toLong()
                    val sec = m.groupValues[2].toLong()
                    val frac = m.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0L
                    val txt = m.groupValues[4].trim()
                    if (txt.isEmpty()) null else ((min * 60 + sec) * 1000 + frac) to txt
                } else {
                    val trimmed = line.trim()
                    if (trimmed.isEmpty()) null else null to trimmed
                }
            }
            value = false to parsed
        }
    }

    val (loading, lines) = lyricsState
    val activeIdx = remember(lines, positionMs) {
        lines.indexOfLast { (ms, _) -> ms != null && ms <= positionMs }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (cur == null) {
            item {
                Text("Play a song to view live synced lyrics.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
            }
        } else if (loading) {
            item {
                Row(Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Looking up lyrics on LRCLIB...")
                }
            }
        } else if (lines.isEmpty()) {
            item {
                Text("No lyrics found for \"${cur.title}\".", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
            }
        } else {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(cur.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        val quote = lines.getOrNull(activeIdx.coerceAtLeast(0))?.second ?: lines.first().second
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "\"$quote\"\n- ${cur.title}")
                        context.startActivity(Intent.createChooser(send, "Share lyric quote").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }) {
                        Icon(Icons.Outlined.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share quote")
                    }
                }
            }
            itemsIndexed(lines) { index, (ms, text) ->
                val active = index == activeIdx
                Text(
                    text = text,
                    fontSize = if (active) 20.sp else 16.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = ms != null) { ms?.let(vm.player::seekTo) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AudioFxView(
    vm: StudioViewModel,
    eq: com.muvipattern.studio.EqualizerState,
    speed: Float,
    normalize: Boolean,
    sleepActive: Boolean,
    sleepEndOfTrack: Boolean,
    sleepRemainingMs: Long,
    bottomPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Equalizer Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = if (Studio.colors.dark) null else BorderStroke(1.dp, Studio.colors.separator),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Equalizer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(if (eq.available) "Hardware audio effects" else "Play a song to enable Equalizer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = eq.enabled, onCheckedChange = { vm.player.setEqualizerEnabled(it) }, enabled = eq.available)
                    }

                    if (eq.presets.isNotEmpty()) {
                        Text("Presets", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            eq.presets.forEachIndexed { index, name ->
                                FilterChip(
                                    selected = eq.preset == index,
                                    onClick = { vm.player.setEqualizerPreset(index) },
                                    label = { Text(name) },
                                    enabled = eq.enabled,
                                )
                            }
                        }
                    }

                    eq.bands.forEach { band ->
                        val hz = if (band.centerHz >= 1000) "${band.centerHz / 1000} kHz" else "${band.centerHz} Hz"
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(hz, style = MaterialTheme.typography.bodySmall)
                                Text("${band.level / 100} dB", style = MaterialTheme.typography.bodySmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Slider(
                                value = band.level.toFloat(),
                                onValueChange = { vm.player.setEqualizerBand(band.index, it.toInt()) },
                                valueRange = band.minLevel.toFloat()..band.maxLevel.toFloat(),
                                enabled = eq.enabled,
                            )
                        }
                    }

                    if (eq.bassBoostSupported) {
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Bass Boost", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("${(eq.bassBoost / 10)}%", style = MaterialTheme.typography.bodySmall.tabular())
                            }
                            Slider(
                                value = eq.bassBoost.toFloat(),
                                onValueChange = { vm.player.setBassBoost(it.toInt()) },
                                valueRange = 0f..1000f,
                                enabled = eq.enabled,
                            )
                        }
                    }
                }
            }
        }

        // Tempo & Normalization
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = if (Studio.colors.dark) null else BorderStroke(1.dp, Studio.colors.separator),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Volume normalization", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Keep loudness consistent across tracks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = normalize, onCheckedChange = { v -> vm.updateSettings { it.copy(library = it.library.copy(normalize = v)) } })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Speed, null, modifier = Modifier.size(18.dp))
                        Text("Playback speed: ${"%.2f".format(speed)}x", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { s ->
                            FilterChip(selected = kotlin.math.abs(speed - s) < 0.05f, onClick = { vm.player.setSpeed(s) }, label = { Text("${s}x") })
                        }
                    }
                }
            }
        }

        // Sleep Timer
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = if (Studio.colors.dark) null else BorderStroke(1.dp, Studio.colors.separator),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Bedtime, null, modifier = Modifier.size(18.dp))
                        Text(
                            if (sleepActive) (if (sleepEndOfTrack) "Sleep timer: End of track" else "Sleep timer: ${(sleepRemainingMs / 60_000L) + 1} min left")
                            else "Sleep timer",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15, 30, 45, 60).forEach { min ->
                            OutlinedButton(onClick = { vm.player.setSleepTimer(min) }) { Text("${min}m") }
                        }
                        OutlinedButton(onClick = { vm.player.setSleepAtEndOfTrack() }) { Text("End of track") }
                        if (sleepActive) TextButton(onClick = { vm.player.cancelSleepTimer() }) { Text("Cancel") }
                    }
                }
            }
        }

        // Audio & Playback Settings (Streaming, Output & Loudness)
        item {
            com.muvipattern.studio.ui.settings.AudioPlaybackSettingsGroup(vm, horizontalPadding = 0.dp)
        }

        // Collaboration & Social + Services & Add-ons
        item {
            com.muvipattern.studio.ui.settings.MusicPlayerServicesGroup(vm, horizontalPadding = 0.dp)
        }
    }
}

@Composable
private fun ListeningStatsView(
    stats: MusicStatsStore,
    songs: List<LibraryItem>,
    onPlaySong: (String) -> Unit,
    bottomPadding: PaddingValues,
) {
    val totalPlays = remember { stats.totalPlays() }
    val top = remember { stats.topSongs() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Studio.colors.bentoViolet,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.BarChart, null, tint = Color.White)
                        Text("Total plays", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        Text("$totalPlays", color = Color.White, style = MaterialTheme.typography.headlineSmall.tabular(), fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Studio.colors.bentoMint,
                    modifier = Modifier.weight(1f),
                ) {
                    val darkInk = Color(0xFF16141E)
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.QueueMusic, null, tint = darkInk)
                        Text("Saved songs", color = darkInk, style = MaterialTheme.typography.bodySmall)
                        Text("${songs.size}", color = darkInk, style = MaterialTheme.typography.headlineSmall.tabular(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (top.isNotEmpty()) {
            item { Text("Most played", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
            itemsIndexed(top) { index, stat ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onPlaySong(stat.id) },
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", style = MaterialTheme.typography.titleMedium.tabular(), fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stat.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                            if (stat.artist.isNotBlank()) Text(stat.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        Text("${stat.plays} plays", style = MaterialTheme.typography.labelMedium.tabular(), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        } else {
            item {
                Text("Play songs in MUVI to build your listening stats.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
            }
        }
    }
}
