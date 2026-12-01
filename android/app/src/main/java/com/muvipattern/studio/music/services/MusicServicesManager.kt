package com.muvipattern.studio.music.services

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ProviderSourceInfo(
    val id: String,
    val name: String,
    val description: String,
    val enabled: Boolean = true,
)

sealed interface JamSessionState {
    data object Disconnected : JamSessionState
    data class Connecting(val roomCode: String? = null) : JamSessionState
    data class Active(
        val roomCode: String,
        val displayName: String,
        val isHost: Boolean,
        val participants: List<String> = emptyList(),
        val currentTrackTitle: String? = null,
        val isPlaying: Boolean = false,
    ) : JamSessionState
    data class Error(val message: String) : JamSessionState
}

data class MusicServicesState(
    // Jam
    val jamDisplayName: String = "Listener",
    val jamServerUrl: String = "wss://jam.clashgram.org/ws",
    // Provider Modules
    val enabledSources: Set<String> = setOf("ytmusic", "spotify", "apple", "deezer", "soundcloud", "bandcamp"),
    // Scrobblers
    val listenBrainzEnabled: Boolean = false,
    val listenBrainzToken: String = "",
    val listenBrainzUrl: String = "https://api.listenbrainz.org",
    val libreFmEnabled: Boolean = false,
    val libreFmUsername: String = "",
    val libreFmSessionKey: String = "",
    val lastFmEnabled: Boolean = false,
    val lastFmUsername: String = "",
    val lastFmSessionKey: String = "",
    val scrobbleCount: Int = 0,
    val lastScrobbleStatus: String = "",
    // YouTube & Sync
    val ytAutoSync: Boolean = true,
    val ytSyncHistory: Boolean = true,
    val ytAudioQuality: String = "Best",
    // Spotify
    val spotifySpDc: String = "",
    val spotifyCanvasEnabled: Boolean = true,
    val spotifySyncLiked: Boolean = false,
) {
    val isSpotifyConnected: Boolean get() = spotifySpDc.isNotBlank()
    val anyScrobblerEnabled: Boolean
        get() = (listenBrainzEnabled && listenBrainzToken.isNotBlank()) ||
            (libreFmEnabled && libreFmSessionKey.isNotBlank()) ||
            (lastFmEnabled && lastFmSessionKey.isNotBlank())
}

val BUILTIN_MUSIC_SOURCES = listOf(
    ProviderSourceInfo("ytmusic", "YouTube Music", "Primary catalog, search & radio streams"),
    ProviderSourceInfo("spotify", "Spotify Metadata", "Track matching, Canvas loops & playlist import"),
    ProviderSourceInfo("apple", "Apple Music", "Album metadata, editorial links & hi-res lookup"),
    ProviderSourceInfo("deezer", "Deezer", "Metadata, ISRC lookup & playlist import"),
    ProviderSourceInfo("soundcloud", "SoundCloud", "Independent artists, mixes & sets"),
    ProviderSourceInfo("bandcamp", "Bandcamp", "Independent releases & albums"),
)

class MusicServicesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("muvi_music_services", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val _state = MutableStateFlow(load())
    val state: StateFlow<MusicServicesState> = _state.asStateFlow()

    private val _jamState = MutableStateFlow<JamSessionState>(JamSessionState.Disconnected)
    val jamState: StateFlow<JamSessionState> = _jamState.asStateFlow()

    private var webSocket: okhttp3.WebSocket? = null
    private var lastScrobbledKey: String? = null

    private fun load(): MusicServicesState {
        val defaultSources = setOf("ytmusic", "spotify", "apple", "deezer", "soundcloud", "bandcamp")
        return MusicServicesState(
            jamDisplayName = prefs.getString("jam_name", "Listener") ?: "Listener",
            jamServerUrl = prefs.getString("jam_server", "wss://jam.clashgram.org/ws") ?: "wss://jam.clashgram.org/ws",
            enabledSources = prefs.getStringSet("enabled_sources", defaultSources) ?: defaultSources,
            listenBrainzEnabled = prefs.getBoolean("lb_enabled", false),
            listenBrainzToken = prefs.getString("lb_token", "") ?: "",
            listenBrainzUrl = prefs.getString("lb_url", "https://api.listenbrainz.org") ?: "https://api.listenbrainz.org",
            libreFmEnabled = prefs.getBoolean("librefm_enabled", false),
            libreFmUsername = prefs.getString("librefm_user", "") ?: "",
            libreFmSessionKey = prefs.getString("librefm_key", "") ?: "",
            lastFmEnabled = prefs.getBoolean("lastfm_enabled", false),
            lastFmUsername = prefs.getString("lastfm_user", "") ?: "",
            lastFmSessionKey = prefs.getString("lastfm_key", "") ?: "",
            scrobbleCount = prefs.getInt("scrobble_count", 0),
            lastScrobbleStatus = prefs.getString("scrobble_status", "") ?: "",
            ytAutoSync = prefs.getBoolean("yt_auto_sync", true),
            ytSyncHistory = prefs.getBoolean("yt_sync_history", true),
            ytAudioQuality = prefs.getString("yt_audio_quality", "Best") ?: "Best",
            spotifySpDc = prefs.getString("spotify_sp_dc", "") ?: "",
            spotifyCanvasEnabled = prefs.getBoolean("spotify_canvas", true),
            spotifySyncLiked = prefs.getBoolean("spotify_sync_liked", false),
        )
    }

    private fun update(transform: (MusicServicesState) -> MusicServicesState) {
        _state.update { prev ->
            val next = transform(prev)
            prefs.edit().apply {
                putString("jam_name", next.jamDisplayName)
                putString("jam_server", next.jamServerUrl)
                putStringSet("enabled_sources", next.enabledSources)
                putBoolean("lb_enabled", next.listenBrainzEnabled)
                putString("lb_token", next.listenBrainzToken)
                putString("lb_url", next.listenBrainzUrl)
                putBoolean("librefm_enabled", next.libreFmEnabled)
                putString("librefm_user", next.libreFmUsername)
                putString("librefm_key", next.libreFmSessionKey)
                putBoolean("lastfm_enabled", next.lastFmEnabled)
                putString("lastfm_user", next.lastFmUsername)
                putString("lastfm_key", next.lastFmSessionKey)
                putInt("scrobble_count", next.scrobbleCount)
                putString("scrobble_status", next.lastScrobbleStatus)
                putBoolean("yt_auto_sync", next.ytAutoSync)
                putBoolean("yt_sync_history", next.ytSyncHistory)
                putString("yt_audio_quality", next.ytAudioQuality)
                putString("spotify_sp_dc", next.spotifySpDc)
                putBoolean("spotify_canvas", next.spotifyCanvasEnabled)
                putBoolean("spotify_sync_liked", next.spotifySyncLiked)
            }.apply()
            next
        }
    }

    fun toggleSource(id: String) {
        update { s ->
            val next = if (id in s.enabledSources) {
                if (s.enabledSources.size > 1) s.enabledSources - id else s.enabledSources
            } else {
                s.enabledSources + id
            }
            s.copy(enabledSources = next)
        }
    }

    fun setListenBrainz(enabled: Boolean, token: String, url: String = state.value.listenBrainzUrl) {
        update { it.copy(listenBrainzEnabled = enabled, listenBrainzToken = token.trim(), listenBrainzUrl = url.trim().ifEmpty { "https://api.listenbrainz.org" }) }
    }

    fun setLibreFm(enabled: Boolean, username: String, sessionKey: String) {
        update { it.copy(libreFmEnabled = enabled, libreFmUsername = username.trim(), libreFmSessionKey = sessionKey.trim()) }
    }

    fun setLastFm(enabled: Boolean, username: String, sessionKey: String) {
        update { it.copy(lastFmEnabled = enabled, lastFmUsername = username.trim(), lastFmSessionKey = sessionKey.trim()) }
    }

    fun setYouTubeSync(autoSync: Boolean, syncHistory: Boolean, audioQuality: String) {
        update { it.copy(ytAutoSync = autoSync, ytSyncHistory = syncHistory, ytAudioQuality = audioQuality) }
    }

    fun setSpotify(spDc: String, canvasEnabled: Boolean, syncLiked: Boolean) {
        update { it.copy(spotifySpDc = spDc.trim(), spotifyCanvasEnabled = canvasEnabled, spotifySyncLiked = syncLiked) }
    }

    fun disconnectSpotify() {
        update { it.copy(spotifySpDc = "", spotifySyncLiked = false) }
    }

    fun setJamConfig(displayName: String, serverUrl: String) {
        update {
            it.copy(
                jamDisplayName = displayName.trim().ifEmpty { "Listener" },
                jamServerUrl = serverUrl.trim().ifEmpty { "wss://jam.clashgram.org/ws" },
            )
        }
    }

    suspend fun testListenBrainz(token: String, baseUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase = baseUrl.trim().ifEmpty { "https://api.listenbrainz.org" }.trimEnd('/')
            val req = Request.Builder()
                .url("$cleanBase/1/validate-token")
                .header("Authorization", "Token ${token.trim()}")
                .header("User-Agent", "MUVI/1.1.4")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                val json = JSONObject(body)
                if (resp.isSuccessful && json.optBoolean("valid", false)) {
                    val user = json.optString("user_name", "Connected")
                    "Verified as $user"
                } else {
                    error(json.optString("message", "HTTP ${resp.code}"))
                }
            }
        }
    }

    fun onTrackStarted(title: String, artist: String, album: String?, durationMs: Long) {
        val cleanTitle = title.trim()
        val cleanArtist = artist.trim().ifEmpty { "Unknown Artist" }
        if (cleanTitle.isEmpty()) return
        val key = "$cleanTitle|$cleanArtist"
        if (key == lastScrobbledKey) return
        lastScrobbledKey = key

        val s = _state.value
        if (s.listenBrainzEnabled && s.listenBrainzToken.isNotBlank()) {
            scope.launch {
                submitListenBrainz(s.listenBrainzUrl, s.listenBrainzToken, cleanTitle, cleanArtist, album, durationMs)
            }
        }
        val jam = _jamState.value
        if (jam is JamSessionState.Active && jam.isHost) {
            sendJamTrack(cleanTitle, cleanArtist, durationMs)
        }
    }

    private fun submitListenBrainz(baseUrl: String, token: String, title: String, artist: String, album: String?, durationMs: Long) {
        try {
            val metadata = JSONObject().apply {
                put("track_name", title)
                put("artist_name", artist)
                if (!album.isNullOrBlank()) put("release_name", album)
                if (durationMs > 0) {
                    put("additional_info", JSONObject().apply {
                        put("duration_ms", durationMs)
                        put("submission_client", "MUVI")
                    })
                }
            }
            val payload = JSONObject().apply {
                put("listen_type", "single")
                put("payload", JSONArray().apply {
                    put(JSONObject().apply {
                        put("listened_at", System.currentTimeMillis() / 1000L)
                        put("track_metadata", metadata)
                    })
                })
            }
            val req = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/1/submit-listens")
                .header("Authorization", "Token $token")
                .header("User-Agent", "MUVI/1.1.4")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    update { it.copy(scrobbleCount = it.scrobbleCount + 1, lastScrobbleStatus = "Scrobbled \"$title\" to ListenBrainz") }
                } else {
                    update { it.copy(lastScrobbleStatus = "ListenBrainz HTTP ${resp.code}") }
                }
            }
        } catch (t: Throwable) {
            update { it.copy(lastScrobbleStatus = "ListenBrainz error: ${t.message}") }
        }
    }

    fun hostJamRoom() {
        connectJam(roomCode = null, isHost = true)
    }

    fun joinJamRoom(code: String) {
        val clean = code.trim().uppercase()
        if (clean.length < 4) {
            _jamState.value = JamSessionState.Error("Enter a valid room code.")
            return
        }
        connectJam(roomCode = clean, isHost = false)
    }

    fun leaveJamRoom() {
        runCatching { webSocket?.close(1000, "Left") }
        webSocket = null
        _jamState.value = JamSessionState.Disconnected
    }

    private fun connectJam(roomCode: String?, isHost: Boolean) {
        leaveJamRoom()
        val s = _state.value
        val displayName = s.jamDisplayName.ifEmpty { "Listener" }
        _jamState.value = JamSessionState.Connecting(roomCode)
        val req = try {
            Request.Builder().url(s.jamServerUrl).build()
        } catch (t: Throwable) {
            _jamState.value = JamSessionState.Error("Invalid server URL: ${t.message}")
            return
        }
        val userId = UUID.randomUUID().toString().take(8)
        webSocket = client.newWebSocket(req, object : okhttp3.WebSocketListener() {
            override fun onOpen(webSocket: okhttp3.WebSocket, response: Response) {
                val msg = JSONObject().apply {
                    put("type", if (isHost) "create_room" else "join_room")
                    put("userId", userId)
                    put("displayName", displayName)
                    if (!roomCode.isNullOrBlank()) put("roomCode", roomCode)
                }
                webSocket.send(msg.toString())
            }

            override fun onMessage(webSocket: okhttp3.WebSocket, text: String) {
                runCatching {
                    val obj = JSONObject(text)
                    val type = obj.optString("type")
                    when (type) {
                        "room_created", "room_joined", "room_state" -> {
                            val code = obj.optString("roomCode", roomCode ?: "MUVI")
                            val arr = obj.optJSONArray("participants")
                            val names = buildList {
                                if (arr != null) {
                                    for (i in 0 until arr.length()) {
                                        val p = arr.optJSONObject(i)
                                        add(p?.optString("displayName") ?: arr.optString(i))
                                    }
                                }
                                if (isEmpty()) add(displayName)
                            }
                            val trackObj = obj.optJSONObject("currentTrack")
                            _jamState.value = JamSessionState.Active(
                                roomCode = code,
                                displayName = displayName,
                                isHost = isHost,
                                participants = names,
                                currentTrackTitle = trackObj?.optString("title"),
                                isPlaying = obj.optBoolean("isPlaying", false),
                            )
                        }
                        "error" -> {
                            _jamState.value = JamSessionState.Error(obj.optString("message", "Jam error"))
                        }
                    }
                }
            }

            override fun onFailure(webSocket: okhttp3.WebSocket, t: Throwable, response: Response?) {
                _jamState.value = JamSessionState.Error(t.message ?: "Connection failed")
            }

            override fun onClosed(webSocket: okhttp3.WebSocket, code: Int, reason: String) {
                if (_jamState.value !is JamSessionState.Error) {
                    _jamState.value = JamSessionState.Disconnected
                }
            }
        })
    }

    private fun sendJamTrack(title: String, artist: String, durationMs: Long) {
        val msg = JSONObject().apply {
            put("type", "sync_track")
            put("track", JSONObject().apply {
                put("title", title)
                put("artist", artist)
                put("durationMs", durationMs)
            })
            put("isPlaying", true)
        }
        runCatching { webSocket?.send(msg.toString()) }
    }
}
