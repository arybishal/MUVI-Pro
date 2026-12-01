package com.muvipattern.studio

import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

data class YtMusicTrack(
    val id: String,
    val url: String,
    val title: String,
    val artist: String?,
    val durationSec: Double?,
    val thumbnail: String?,
)

/**
 * Direct YouTube Music search and audio stream resolution:
 * - Fast InnerTube WEB_REMIX search (~300ms, no Python startup delay)
 * - Initialized download-engine fallback for search & direct audio stream URL (-f bestaudio/best -g)
 */
object YouTubeMusicStream {
    private const val INNERTUBE_SEARCH = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false"

    fun search(query: String, limit: Int = 20, ensureInit: () -> Unit = {}): List<YtMusicTrack> {
        val q = query.trim()
        if (q.isBlank()) return emptyList()
        val innerTube = runCatching { searchInnerTube(q, limit) }.getOrDefault(emptyList())
        if (innerTube.isNotEmpty()) return innerTube
        return searchViaEngine(q, limit, ensureInit)
    }

    private fun searchInnerTube(query: String, limit: Int): List<YtMusicTrack> {
        val body = JSONObject().apply {
            put(
                "context",
                JSONObject().put(
                    "client",
                    JSONObject()
                        .put("clientName", "WEB_REMIX")
                        .put("clientVersion", "1.20250101.01.00")
                        .put("hl", "en")
                        .put("gl", "US"),
                ),
            )
            put("query", query)
            // Songs filter
            put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV")
        }.toString()

        val conn = (URL(INNERTUBE_SEARCH).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 12_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            setRequestProperty("Origin", "https://music.youtube.com")
        }
        conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        if (conn.responseCode !in 200..299) return emptyList()
        val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val out = ArrayList<YtMusicTrack>()
        collectMusicItems(root, out, limit)
        return out.distinctBy { it.id }.take(limit)
    }

    private fun collectMusicItems(node: Any?, out: MutableList<YtMusicTrack>, limit: Int) {
        if (out.size >= limit || node == null) return
        when (node) {
            is JSONObject -> {
                val renderer = node.optJSONObject("musicResponsiveListItemRenderer")
                if (renderer != null) {
                    parseRenderer(renderer)?.let { out.add(it) }
                    return
                }
                val keys = node.keys()
                while (keys.hasNext() && out.size < limit) {
                    collectMusicItems(node.opt(keys.next()), out, limit)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    if (out.size >= limit) break
                    collectMusicItems(node.opt(i), out, limit)
                }
            }
        }
    }

    private fun parseRenderer(r: JSONObject): YtMusicTrack? {
        val videoId = r.optJSONObject("playlistItemData")?.optString("videoId")?.takeIf { it.isNotBlank() }
            ?: r.optJSONObject("overlay")
                ?.optJSONObject("musicItemThumbnailOverlayRenderer")
                ?.optJSONObject("content")
                ?.optJSONObject("musicPlayButtonRenderer")
                ?.optJSONObject("playNavigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optString("videoId")?.takeIf { it.isNotBlank() }
            ?: return null

        val cols = r.optJSONArray("flexColumns") ?: return null
        val title = flexText(cols.optJSONObject(0))?.takeIf { it.isNotBlank() } ?: return null
        val subtitleRuns = cols.optJSONObject(1)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")
        var artist: String? = null
        var durationSec: Double? = null
        if (subtitleRuns != null) {
            val parts = ArrayList<String>()
            for (i in 0 until subtitleRuns.length()) {
                val t = subtitleRuns.optJSONObject(i)?.optString("text")?.trim().orEmpty()
                if (t.isNotEmpty() && t != "•" && t != "·") parts.add(t)
            }
            val durPart = parts.lastOrNull { it.matches(Regex("""\d{1,2}:\d{2}(:\d{2})?""")) }
            if (durPart != null) durationSec = parseDurationSec(durPart)
            artist = parts.firstOrNull { !it.equals("Song", ignoreCase = true) && it != durPart }
        }

        val thumbs = r.optJSONObject("thumbnail")
            ?.optJSONObject("musicThumbnailRenderer")
            ?.optJSONObject("thumbnail")
            ?.optJSONArray("thumbnails")
        val thumb = if (thumbs != null && thumbs.length() > 0) {
            thumbs.optJSONObject(thumbs.length() - 1)?.optString("url")?.takeIf { it.isNotBlank() }
        } else null

        return YtMusicTrack(
            id = videoId,
            url = "https://music.youtube.com/watch?v=$videoId",
            title = title,
            artist = artist,
            durationSec = durationSec,
            thumbnail = thumb ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
        )
    }

    private fun flexText(col: JSONObject?): String? {
        val runs = col?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs") ?: return null
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
        }
        return sb.toString().trim()
    }

    private fun parseDurationSec(text: String): Double? {
        val parts = text.split(':').mapNotNull { it.toLongOrNull() }
        return when (parts.size) {
            2 -> (parts[0] * 60 + parts[1]).toDouble()
            3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]).toDouble()
            else -> null
        }
    }

    private fun searchViaEngine(query: String, limit: Int, ensureInit: () -> Unit): List<YtMusicTrack> {
        ensureInit()
        val request = YoutubeDLRequest("ytsearch$limit:$query").apply {
            addOption("--ignore-config")
            addOption("--no-warnings")
            addOption("--flat-playlist")
            addOption("--dump-single-json")
        }
        val response = YoutubeDL.getInstance().execute(request, null, null)
        val raw = response.out.orEmpty()
        if (raw.isBlank()) return emptyList()
        val entries = JSONObject(raw).optJSONArray("entries") ?: return emptyList()
        val out = ArrayList<YtMusicTrack>(entries.length())
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            val id = e.optString("id").takeIf { it.isNotBlank() } ?: continue
            val title = e.optString("title").takeIf { it.isNotBlank() } ?: continue
            val artist = e.optString("artist").takeIf { it.isNotBlank() }
                ?: e.optString("uploader").takeIf { it.isNotBlank() }
                ?: e.optString("channel").takeIf { it.isNotBlank() }
            val duration = e.optDouble("duration").takeIf { !it.isNaN() && it > 0.0 }
            val thumb = Formats.thumbnail(e) ?: "https://i.ytimg.com/vi/$id/hqdefault.jpg"
            out.add(YtMusicTrack(id = id, url = "https://music.youtube.com/watch?v=$id", title = title, artist = artist, durationSec = duration, thumbnail = thumb))
        }
        return out
    }

    fun resolveAudioStreamUrl(videoUrl: String, ensureInit: () -> Unit = {}): String? {
        ensureInit()
        val request = YoutubeDLRequest(videoUrl).apply {
            addOption("--ignore-config")
            addOption("--no-warnings")
            addOption("--no-playlist")
            addOption("-f", "bestaudio/best")
            addOption("-g")
        }
        val response = YoutubeDL.getInstance().execute(request, null, null)
        return response.out
            ?.lineSequence()
            ?.map { it.trim() }
            ?.firstOrNull { it.startsWith("http://") || it.startsWith("https://") }
    }
}
