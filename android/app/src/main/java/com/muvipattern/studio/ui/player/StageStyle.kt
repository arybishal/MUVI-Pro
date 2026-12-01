package com.muvipattern.studio.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.muvipattern.studio.LibraryItemKind
import com.muvipattern.studio.ui.UiTags
import com.muvipattern.studio.ui.components.LiquidGlassIconButton
import com.muvipattern.studio.ui.library.ArtTile
import com.muvipattern.studio.ui.library.rememberArtworkColor
import com.muvipattern.studio.ui.theme.LocalPlayerBackdrop
import com.muvipattern.studio.ui.theme.Motion
import com.muvipattern.studio.ui.theme.Studio
import com.muvipattern.studio.ui.theme.spring

/**
 * The cover with the swipes every style keeps: left and right for next and previous, down to close.
 */
@Composable
internal fun FullCover(s: FullScope, modifier: Modifier = Modifier, wide: Boolean = false, overlay: @Composable BoxScope.() -> Unit = {}) {
    val vm = s.vm
    val item = s.item
    val swipe = rememberSwipeState(Studio.reducedMotion)
    val actions = SwipeActions(s.state.hasPrevious, s.state.hasNext, vm.player::previousItem, vm.player::next, { vm.fullPlayer = false }, onEdge = vm::sayQueueEdge)
    val artScale by animateFloatAsState(
        targetValue = if (s.state.playing || s.pictureOn || wide) 1f else 0.96f,
        animationSpec = Motion.snappy.spring(),
        label = "artScale",
    )
    Box(
        modifier
            .playerSwipe(swipe, actions, vertical = false)
            .graphicsLayer { scaleX = artScale; scaleY = artScale }
            .testTag("cover-swipe"),
    ) {
        CoverPane(
            s.art, s.current, s.motion, Modifier.swipeOffset(swipe), picture = if (s.pictureOn && vm.video == null) vm.player.player else null, pictureOn = s.pictureOn,
            switch = if (s.hasPicture) { { place ->
                SongVideoSwitch(
                    video = s.pictureOn, onPicture = true, modifier = place,
                    onChange = { toVideo -> if (item?.musicVideo == true) vm.chooseSide(toVideo) else if (item != null) { if (toVideo) vm.showVideoSongPicture(item) else vm.listenToVideoSong(item) } },
                )
            } } else null,
            onFullScreen = vm::openPictureFullScreen, wide = wide, overlay = overlay,
        )
    }
}

/**
 * Exact LastWave Screen 2 Now Playing layout:
 * - Full-bleed artwork filling the top ~56% of the screen, fading smoothly into the dark/ambient scrim
 * - Metadata row: Title + Artist on left, circular Liquid Glass Heart & Lyrics buttons on right
 * - WavySeekBar + elapsed / -remaining + centered Audio FX / Quality pill
 * - LastWaveMainControls (circular |< + wide || Pause pill + circular >|)
 * - LastWaveUtilityRow (Shuffle + [ EQ | Queue ] + Repeat)
 */
@Composable
internal fun ColumnScope.StageBody(s: FullScope, pane: Pane, setPane: (Pane) -> Unit) {
    val vm = s.vm
    val cur = s.current
    val isDark = Studio.colors.dark
    val waveAccent = rememberArtworkColor(s.art, MaterialTheme.colorScheme.primary)
    val backdropColor = if (isDark) Color(0xFF0E0D13) else MaterialTheme.colorScheme.surface

    Box(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .stage(s.motion, 0.3f, 0.75f, riseDp = 0f)
            .testTag(PlayerStyleTags.body(PlayerStyles.STAGE)),
    ) {
        when (pane) {
            Pane.COVER -> {
                val swipe = rememberSwipeState(Studio.reducedMotion)
                val actions = SwipeActions(s.state.hasPrevious, s.state.hasNext, vm.player::previousItem, vm.player::next, { vm.fullPlayer = false }, onEdge = vm::sayQueueEdge)
                Box(
                    Modifier
                        .fillMaxSize()
                        .playerSwipe(swipe, actions, vertical = false)
                        .swipeOffset(swipe),
                ) {
                    ArtTile(
                        model = s.art,
                        seed = cur?.title.orEmpty(),
                        kind = LibraryItemKind.AUDIO,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(0.dp),
                        fixedPx = PLAYER_ART_PX,
                    )
                    // Smooth vertical scrim fading artwork into the lower control stage
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.20f),
                                    0.45f to Color.Transparent,
                                    0.78f to backdropColor.copy(alpha = 0.68f),
                                    1f to backdropColor.copy(alpha = 0.96f),
                                ),
                            ),
                    )
                }
            }
            Pane.LYRICS -> LyricsPane(vm, cur?.id, s.item, s.reduced)
            Pane.QUEUE -> QueuePane(vm, s.state)
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(backdropColor.copy(alpha = 0.92f))
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 6.dp, bottom = 14.dp)
            .testTag("player-controls"),
    ) {
        // Title + Artist on left, circular Liquid Glass Like & Lyrics buttons on right
        Row(
            modifier = Modifier.fillMaxWidth().stage(s.motion, 0.35f, 0.75f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    cur?.title.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (s.state.playing) Modifier.basicMarquee() else Modifier,
                )
                Text(
                    cur?.artist?.takeIf { it.isNotBlank() } ?: "Unknown artist",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val fav = s.item?.favorite == true
            LiquidGlassIconButton(
                onClick = { s.item?.let { vm.lib.setFavorite(it.id, !it.favorite) } },
                enabled = s.item != null,
                size = 42.dp,
                backdrop = LocalPlayerBackdrop.current,
                contentColor = if (fav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            ) {
                Icon(
                    if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (fav) "Remove from favorites" else "Add to favorites",
                    modifier = Modifier.size(20.dp),
                )
            }
            LiquidGlassIconButton(
                onClick = { setPane(if (pane == Pane.LYRICS) Pane.COVER else Pane.LYRICS) },
                size = 42.dp,
                backdrop = LocalPlayerBackdrop.current,
                contentColor = if (pane == Pane.LYRICS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(UiTags.FULL_LYRICS_TOGGLE),
            ) {
                Icon(
                    Icons.Outlined.FormatQuote,
                    contentDescription = "Lyrics",
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        WavySeekBar(
            vm = vm,
            isPlaying = s.state.playing,
            accentColor = waveAccent,
            modifier = Modifier.stage(s.motion, 0.4f, 0.8f),
        )

        // Centered Audio FX / Quality pill (matching LastWave Screen 2)
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(100),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                modifier = Modifier.clip(RoundedCornerShape(100)).clickable { s.openSheet("eq") },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Outlined.GraphicEq, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Lossless · AutoEQ ›",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        LastWaveMainControls(
            vm = vm,
            state = s.state,
            isDark = isDark,
            modifier = Modifier.stage(s.motion, 0.45f, 0.85f),
        )
        Spacer(Modifier.height(14.dp))
        LastWaveUtilityRow(
            vm = vm,
            state = s.state,
            pane = pane,
            onPaneChange = setPane,
            onOpenSheet = s.openSheet,
            isDark = isDark,
            modifier = Modifier.stage(s.motion, 0.5f, 0.9f),
        )
    }
}
