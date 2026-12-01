package com.muvipattern.studio.ui.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.muvipattern.studio.EqualizerState
import com.muvipattern.studio.SleepTimerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Self-contained ExoPlayer-backed [PlayerPort] for playing downloaded videos directly
 * in [VideoPlayerScreen] when they are not in the Library index or when Library mode is off.
 */
internal class DirectVideoPort(
    context: Context,
    uri: Uri,
    private val title: String,
) : PlayerPort {
    private val exo = ExoPlayer.Builder(context.applicationContext).build()
    override val player: Player get() = exo

    private val _ui = MutableStateFlow(
        PlayerUi(
            queue = listOf(QueueEntry(id = uri.toString(), title = title, artist = null, durationMs = null, video = true)),
            index = 0,
            connected = true,
            playing = true,
        )
    )
    override val ui: StateFlow<PlayerUi> = _ui

    private val _position = MutableStateFlow(PlayPosition())
    override val position: StateFlow<PlayPosition> = _position

    private val _tracks = MutableStateFlow(MediaTracks())
    override val tracks: StateFlow<MediaTracks> = _tracks

    private val _sleepTimer = MutableStateFlow(SleepTimerState())
    override val sleepTimer: StateFlow<SleepTimerState> = _sleepTimer

    private val _equalizer = MutableStateFlow(EqualizerState())
    override val equalizer: StateFlow<EqualizerState> = _equalizer

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            syncPosition()
            if (exo.isPlaying) handler.postDelayed(this, 250)
        }
    }

    init {
        exo.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _ui.value = _ui.value.copy(playing = isPlaying, buffering = exo.playbackState == Player.STATE_BUFFERING)
                handler.removeCallbacks(ticker)
                if (isPlaying) handler.post(ticker)
                syncPosition()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                _ui.value = _ui.value.copy(
                    buffering = playbackState == Player.STATE_BUFFERING,
                    playing = exo.isPlaying,
                )
                syncPosition()
            }

            override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
                _ui.value = _ui.value.copy(speed = playbackParameters.speed)
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                _ui.value = _ui.value.copy(repeat = repeatMode)
            }

            override fun onTracksChanged(tracks: Tracks) {
                syncTracks(tracks)
            }
        })
        exo.setMediaItem(MediaItem.fromUri(uri))
        exo.prepare()
        exo.playWhenReady = true
    }

    private fun syncPosition() {
        val dur = exo.duration.takeIf { it != C.TIME_UNSET && it >= 0 } ?: 0L
        val pos = exo.currentPosition.coerceAtLeast(0L)
        val buf = exo.bufferedPosition.coerceAtLeast(0L)
        _position.value = PlayPosition(pos, dur, buf)
    }

    private fun syncTracks(tracks: Tracks) {
        val audio = mutableListOf<TrackChoice>()
        val text = mutableListOf<TrackChoice>()
        var textDisabled = true
        var vw = 0
        var vh = 0
        tracks.groups.forEachIndexed { gi, group ->
            for (ti in 0 until group.length) {
                val fmt = group.getTrackFormat(ti)
                val selected = group.isTrackSelected(ti)
                when (group.type) {
                    C.TRACK_TYPE_VIDEO -> if (selected) { vw = fmt.width; vh = fmt.height }
                    C.TRACK_TYPE_AUDIO -> audio.add(TrackChoice("$gi:$ti", fmt.label ?: fmt.language ?: "Audio ${audio.size + 1}", selected))
                    C.TRACK_TYPE_TEXT -> {
                        if (selected) textDisabled = false
                        text.add(TrackChoice("$gi:$ti", fmt.label ?: fmt.language ?: "Subtitle ${text.size + 1}", selected))
                    }
                }
            }
        }
        _tracks.value = MediaTracks(audio, text, textDisabled, vw, vh)
    }

    override fun playNow(ids: List<String>, index: Int, startMs: Long, play: Boolean, watch: Boolean) {}
    override fun playNext(ids: List<String>) {}
    override fun addToQueue(ids: List<String>) {}
    override fun play() { exo.play() }
    override fun pause() { exo.pause() }
    override fun next() {}
    override fun previous() { exo.seekTo(0) }
    override fun seekTo(ms: Long) { exo.seekTo(ms.coerceAtLeast(0L)); syncPosition() }
    override fun skipTo(index: Int) {}
    override fun removeAt(index: Int) {}
    override fun move(from: Int, to: Int) {}
    override fun clearQueue() {}
    override fun clearUpcoming() {}
    override fun setShuffle(on: Boolean) {}
    override fun setRepeat(mode: Int) { exo.repeatMode = mode }
    override fun setSpeed(speed: Float) { exo.setPlaybackSpeed(speed) }

    override fun selectAudio(id: String) = selectTrack(id, C.TRACK_TYPE_AUDIO)
    override fun selectText(id: String?) {
        val builder = exo.trackSelectionParameters.buildUpon()
        if (id == null) {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            exo.trackSelectionParameters = builder.build()
        } else {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            exo.trackSelectionParameters = builder.build()
            selectTrack(id, C.TRACK_TYPE_TEXT)
        }
    }

    private fun selectTrack(id: String, type: Int) {
        val parts = id.split(':')
        val gi = parts.getOrNull(0)?.toIntOrNull() ?: return
        val ti = parts.getOrNull(1)?.toIntOrNull() ?: return
        val group = exo.currentTracks.groups.getOrNull(gi) ?: return
        if (group.type != type || ti !in 0 until group.length) return
        exo.trackSelectionParameters = exo.trackSelectionParameters.buildUpon()
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, ti))
            .build()
    }

    override fun setSleepTimer(minutes: Int) {}
    override fun setSleepAtEndOfTrack() {}
    override fun cancelSleepTimer() {}
    override fun setEqualizerEnabled(enabled: Boolean) {}
    override fun setEqualizerPreset(preset: Int) {}
    override fun setEqualizerBand(band: Int, level: Int) {}
    override fun setBassBoost(strength: Int) {}
    override fun connectIfSaved() {}

    override fun release() {
        handler.removeCallbacks(ticker)
        exo.release()
    }
}
