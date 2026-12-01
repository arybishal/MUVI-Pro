package com.muvipattern.studio.music.services

import android.content.Context
import android.content.SharedPreferences
import com.muvipattern.studio.DownloadPreset
import com.muvipattern.studio.FormatRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DownloadQualityOption(
    val title: String,
    val badge: String,
    val description: String,
    val target: String,
    val quality: String,
    val preset: DownloadPreset,
)

val DOWNLOAD_QUALITY_OPTIONS = listOf(
    DownloadQualityOption(
        title = "Dolby Atmos",
        badge = "ATMOS",
        description = "Spatial Immersive Audio · Master Audio",
        target = "m4a",
        quality = "best",
        preset = DownloadPreset.M4A,
    ),
    DownloadQualityOption(
        title = "Hi-Res Audio (Max)",
        badge = "24-BIT / 192k",
        description = "Up to 24-bit / 192 kHz · Studio Master FLAC",
        target = "flac",
        quality = "best",
        preset = DownloadPreset.FLAC,
    ),
    DownloadQualityOption(
        title = "Hi-Res Audio",
        badge = "24-BIT / 96k",
        description = "24-bit / 96 kHz · Studio FLAC",
        target = "flac",
        quality = "best",
        preset = DownloadPreset.FLAC,
    ),
    DownloadQualityOption(
        title = "CD Lossless",
        badge = "16-BIT / 44.1k",
        description = "16-bit / 44.1 kHz · Bit-Exact CD FLAC",
        target = "flac",
        quality = "best",
        preset = DownloadPreset.FLAC,
    ),
    DownloadQualityOption(
        title = "Standard Quality",
        badge = "320 kbps",
        description = "320 kbps · High-Bitrate MP3 / AAC",
        target = "mp3",
        quality = "320",
        preset = DownloadPreset.MP3,
    ),
    DownloadQualityOption(
        title = "Data Saver",
        badge = "96 kbps",
        description = "96 kbps · High Efficiency AAC",
        target = "m4a",
        quality = "128",
        preset = DownloadPreset.M4A,
    ),
    DownloadQualityOption(
        title = "YouTube Music",
        badge = "YOUTUBE",
        description = "128-256 kbps · YouTube Music AAC / Opus stream",
        target = "opus",
        quality = "best",
        preset = DownloadPreset.OPUS,
    ),
)

data class AudioPlaybackState(
    // Audio & Streaming
    val wifiQuality: String = "Hi-Res Lossless",
    val cellularQuality: String = "Standard (320 kbps)",
    val downloadQuality: String = "Hi-Res Audio (Max)",
    val playbackStartMode: String = "Best quality first",
    val bitPerfectMode: Boolean = false,
    val autoMixEnabled: Boolean = false,
    val musicHapticsEnabled: Boolean = false,
    val autoplaySimilar: Boolean = true,
    val crossfadeEnabled: Boolean = false,
    val crossfadeSeconds: Int = 5,
    val keepScreenAwakeOnLyrics: Boolean = false,
    val stopOnAppClosed: Boolean = false,
    val pauseAtVolumeZero: Boolean = false,
    val downloadSyncedLyrics: Boolean = true,
    // Output & Loudness
    val usbExclusiveOutput: Boolean = false,
    val internalDirectOutput: Boolean = false,
    val softwareVolumeUsb: Boolean = false,
    val loudnessNormalization: String = "Off",
    val systemAudioEffects: Boolean = false,
    val studioMasterClarity: Boolean = true,
    val showAutoEqInVolumePanel: Boolean = true,
)

/**
 * Process-wide reactive store for Audio & Playback settings so both Compose UI and [PlaybackService]
 * share live state without requiring ViewModel references inside the service.
 */
object AudioPlaybackStore {
    private var prefs: SharedPreferences? = null
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun init(context: Context): AudioPlaybackState {
        if (prefs == null) {
            val sp = context.applicationContext.getSharedPreferences("muvi_audio_playback", Context.MODE_PRIVATE)
            prefs = sp
            _state.value = AudioPlaybackState(
                wifiQuality = sp.getString("wifi_quality", "Hi-Res Lossless") ?: "Hi-Res Lossless",
                cellularQuality = sp.getString("cellular_quality", "Standard (320 kbps)") ?: "Standard (320 kbps)",
                downloadQuality = sp.getString("download_quality", "Hi-Res Audio (Max)") ?: "Hi-Res Audio (Max)",
                playbackStartMode = sp.getString("playback_start_mode", "Best quality first") ?: "Best quality first",
                bitPerfectMode = sp.getBoolean("bit_perfect", false),
                autoMixEnabled = sp.getBoolean("automix", false),
                musicHapticsEnabled = sp.getBoolean("music_haptics", false),
                autoplaySimilar = sp.getBoolean("autoplay_similar", true),
                crossfadeEnabled = sp.getBoolean("crossfade_enabled", false),
                crossfadeSeconds = sp.getInt("crossfade_seconds", 5),
                keepScreenAwakeOnLyrics = sp.getBoolean("keep_awake_lyrics", false),
                stopOnAppClosed = sp.getBoolean("stop_on_app_closed", false),
                pauseAtVolumeZero = sp.getBoolean("pause_at_vol_zero", false),
                downloadSyncedLyrics = sp.getBoolean("download_synced_lyrics", true),
                usbExclusiveOutput = sp.getBoolean("usb_exclusive", false),
                internalDirectOutput = sp.getBoolean("internal_direct", false),
                softwareVolumeUsb = sp.getBoolean("software_vol_usb", false),
                loudnessNormalization = sp.getString("loudness_norm", "Off") ?: "Off",
                systemAudioEffects = sp.getBoolean("system_audio_effects", false),
                studioMasterClarity = sp.getBoolean("studio_master_clarity", true),
                showAutoEqInVolumePanel = sp.getBoolean("show_autoeq_volume", true),
            )
        }
        return _state.value
    }

    fun update(context: Context, transform: (AudioPlaybackState) -> AudioPlaybackState) {
        init(context)
        _state.update { prev ->
            val next = transform(prev)
            prefs?.edit()?.apply {
                putString("wifi_quality", next.wifiQuality)
                putString("cellular_quality", next.cellularQuality)
                putString("download_quality", next.downloadQuality)
                putString("playback_start_mode", next.playbackStartMode)
                putBoolean("bit_perfect", next.bitPerfectMode)
                putBoolean("automix", next.autoMixEnabled)
                putBoolean("music_haptics", next.musicHapticsEnabled)
                putBoolean("autoplay_similar", next.autoplaySimilar)
                putBoolean("crossfade_enabled", next.crossfadeEnabled)
                putInt("crossfade_seconds", next.crossfadeSeconds)
                putBoolean("keep_awake_lyrics", next.keepScreenAwakeOnLyrics)
                putBoolean("stop_on_app_closed", next.stopOnAppClosed)
                putBoolean("pause_at_vol_zero", next.pauseAtVolumeZero)
                putBoolean("download_synced_lyrics", next.downloadSyncedLyrics)
                putBoolean("usb_exclusive", next.usbExclusiveOutput)
                putBoolean("internal_direct", next.internalDirectOutput)
                putBoolean("software_vol_usb", next.softwareVolumeUsb)
                putString("loudness_norm", next.loudnessNormalization)
                putBoolean("system_audio_effects", next.systemAudioEffects)
                putBoolean("studio_master_clarity", next.studioMasterClarity)
                putBoolean("show_autoeq_volume", next.showAutoEqInVolumePanel)
            }?.apply()
            next
        }
    }

    fun selectedDownloadOption(): DownloadQualityOption {
        val current = _state.value.downloadQuality
        return DOWNLOAD_QUALITY_OPTIONS.firstOrNull { it.title == current } ?: DOWNLOAD_QUALITY_OPTIONS[1]
    }

    fun resolveDownloadFormatRequest(): FormatRequest.Audio {
        val opt = selectedDownloadOption()
        return FormatRequest.Audio(target = opt.target, quality = opt.quality)
    }
}
