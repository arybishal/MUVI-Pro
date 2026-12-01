package com.muvipattern.studio.ui.browser

import android.content.Context
import android.webkit.WebView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class SearchEngine(val label: String, val searchUrl: String) {
    GOOGLE("Google", "https://www.google.com/search?q="),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q="),
    BING("Bing", "https://www.bing.com/search?q="),
    YOUTUBE("YouTube", "https://m.youtube.com/results?search_query="),
}

data class BrowserBookmark(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val addedAt: Long = System.currentTimeMillis(),
)

data class BrowserHistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis(),
)

data class DetectedMedia(
    val url: String,
    val label: String,
    val mimeHint: String = "",
    val refererUrl: String = "",
    val permalinkUrl: String = "",
)

class BrowserTabState(
    val id: String = UUID.randomUUID().toString(),
    val incognito: Boolean = false,
    initialUrl: String = "",
) {
    var url by mutableStateOf(initialUrl)
    var title by mutableStateOf(if (initialUrl.isBlank()) "New Tab" else initialUrl)
    var loading by mutableStateOf(false)
    var progress by mutableFloatStateOf(0f)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var desktopMode by mutableStateOf(false)
    var mediaPlaying by mutableStateOf(false)
    var blockedAdsCount by mutableIntStateOf(0)
    val detectedMedia = mutableStateListOf<DetectedMedia>()
    var webView: WebView? = null
    var loadSeq by mutableIntStateOf(0)
        private set

    fun navigate(raw: String, engine: SearchEngine) {
        val target = resolveInput(raw, engine)
        if (target.isEmpty()) return
        url = target
        mediaPlaying = false
        detectedMedia.clear()
        loadSeq++
        webView?.loadUrl(target)
    }

    fun goHome() {
        url = ""
        title = "New Tab"
        loading = false
        progress = 0f
        canGoBack = false
        canGoForward = false
        mediaPlaying = false
        detectedMedia.clear()
    }

    fun addDetectedMedia(mediaUrl: String, label: String, mimeHint: String = "", refererUrl: String = "", permalinkUrl: String = "") {
        if (mediaUrl.isBlank() || mediaUrl.startsWith("blob:") || mediaUrl.startsWith("data:")) return
        val existingIdx = detectedMedia.indexOfFirst { it.url == mediaUrl }
        if (existingIdx >= 0) {
            if (permalinkUrl.isNotBlank() && detectedMedia[existingIdx].permalinkUrl.isBlank()) {
                detectedMedia[existingIdx] = detectedMedia[existingIdx].copy(permalinkUrl = permalinkUrl)
            }
            return
        }
        if (detectedMedia.size >= 25) detectedMedia.removeAt(0)
        detectedMedia.add(DetectedMedia(mediaUrl, label, mimeHint, refererUrl, permalinkUrl))
    }
}

class BrowserController(context: Context) {
    private val prefs = context.getSharedPreferences("muvi_browser", Context.MODE_PRIVATE)

    val tabs = mutableStateListOf<BrowserTabState>()
    var activeIndex by mutableIntStateOf(0)
        private set

    val bookmarks = mutableStateListOf<BrowserBookmark>()
    val history = mutableStateListOf<BrowserHistoryEntry>()
    var searchEngine by mutableStateOf(
        SearchEngine.entries.firstOrNull { it.name == prefs.getString("search_engine", "GOOGLE") } ?: SearchEngine.GOOGLE
    )
        private set
    var adBlockEnabled by mutableStateOf(prefs.getBoolean("ad_block", true))
        private set
    var forceDarkWeb by mutableStateOf(prefs.getBoolean("force_dark", false))
        private set

    init {
        loadBookmarks()
        loadHistory()
        if (tabs.isEmpty()) tabs.add(BrowserTabState())
    }

    val activeTab: BrowserTabState
        get() = tabs.getOrElse(activeIndex) {
            if (tabs.isEmpty()) tabs.add(BrowserTabState())
            activeIndex = 0
            tabs[0]
        }

    fun selectTab(index: Int) {
        if (index in tabs.indices) activeIndex = index
    }

    fun newTab(incognito: Boolean = false, initialUrl: String = "") {
        val tab = BrowserTabState(incognito = incognito, initialUrl = initialUrl)
        tabs.add(tab)
        activeIndex = tabs.lastIndex
    }

    fun closeTab(index: Int) {
        if (index !in tabs.indices) return
        val removed = tabs.removeAt(index)
        removed.webView?.destroy()
        removed.webView = null
        if (tabs.isEmpty()) {
            tabs.add(BrowserTabState())
            activeIndex = 0
        } else if (activeIndex >= tabs.size) {
            activeIndex = tabs.lastIndex
        } else if (index < activeIndex) {
            activeIndex--
        }
    }

    fun chooseSearchEngine(engine: SearchEngine) {
        searchEngine = engine
        prefs.edit().putString("search_engine", engine.name).apply()
    }

    fun toggleAdBlock() {
        adBlockEnabled = !adBlockEnabled
        prefs.edit().putBoolean("ad_block", adBlockEnabled).apply()
    }

    fun toggleForceDarkWeb() {
        forceDarkWeb = !forceDarkWeb
        prefs.edit().putBoolean("force_dark", forceDarkWeb).apply()
    }

    fun isBookmarked(url: String): Boolean = url.isNotBlank() && bookmarks.any { it.url == url }

    fun toggleBookmark(title: String, url: String) {
        if (url.isBlank()) return
        val existing = bookmarks.indexOfFirst { it.url == url }
        if (existing >= 0) {
            bookmarks.removeAt(existing)
        } else {
            bookmarks.add(0, BrowserBookmark(title = title.ifBlank { url }, url = url))
        }
        saveBookmarks()
    }

    fun removeBookmark(id: String) {
        bookmarks.removeAll { it.id == id }
        saveBookmarks()
    }

    fun recordHistory(title: String, url: String, incognito: Boolean) {
        if (incognito || url.isBlank() || url == "about:blank") return
        val top = history.firstOrNull()
        if (top != null && top.url == url) {
            if (title.isNotBlank() && top.title != title) {
                history[0] = top.copy(title = title, visitedAt = System.currentTimeMillis())
                saveHistory()
            }
            return
        }
        history.add(0, BrowserHistoryEntry(title = title.ifBlank { url }, url = url))
        if (history.size > 150) history.removeRange(150, history.size)
        saveHistory()
    }

    fun clearHistory() {
        history.clear()
        saveHistory()
    }

    private fun loadBookmarks() {
        val raw = prefs.getString("bookmarks", null) ?: return
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                bookmarks.add(BrowserBookmark(o.optString("id"), o.optString("title"), o.optString("url"), o.optLong("addedAt")))
            }
        }
    }

    private fun saveBookmarks() {
        val arr = JSONArray()
        bookmarks.forEach { b ->
            arr.put(JSONObject().put("id", b.id).put("title", b.title).put("url", b.url).put("addedAt", b.addedAt))
        }
        prefs.edit().putString("bookmarks", arr.toString()).apply()
    }

    private fun loadHistory() {
        val raw = prefs.getString("history", null) ?: return
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                history.add(BrowserHistoryEntry(o.optString("id"), o.optString("title"), o.optString("url"), o.optLong("visitedAt")))
            }
        }
    }

    private fun saveHistory() {
        val arr = JSONArray()
        history.forEach { h ->
            arr.put(JSONObject().put("id", h.id).put("title", h.title).put("url", h.url).put("visitedAt", h.visitedAt))
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }
}

internal fun resolveInput(raw: String, engine: SearchEngine): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        return trimmed
    }
    if (!trimmed.contains(' ') && trimmed.contains('.') && !trimmed.startsWith('.')) {
        return "https://$trimmed"
    }
    return engine.searchUrl + java.net.URLEncoder.encode(trimmed, "UTF-8")
}

internal val MEDIA_EXTENSIONS = listOf(".mp4", ".m3u8", ".mpd", ".webm", ".mkv", ".mp3", ".m4a", ".aac", ".ogg", ".wav", ".flac")

internal fun looksLikeMediaUrl(url: String): Boolean {
    val lower = url.lowercase()
    val clean = lower.substringBefore('?').substringBefore('#')
    if (MEDIA_EXTENSIONS.any { clean.endsWith(it) }) return true
    if (lower.contains("mime_type=video") || lower.contains("/video/tos/") || lower.contains("googlevideo.com/videoplayback")) return true
    return false
}

private val AD_TRACKER_HOSTS = setOf(
    "doubleclick.net",
    "googlesyndication.com",
    "googleadservices.com",
    "adservice.google.com",
    "pagead2.googlesyndication.com",
    "ads.pubmatic.com",
    "adnxs.com",
    "taboola.com",
    "outbrain.com",
    "criteo.com",
    "rubiconproject.com",
    "openx.net",
    "scorecardresearch.com",
    "moatads.com",
)

internal fun isAdOrTrackerHost(host: String?): Boolean {
    if (host.isNullOrBlank()) return false
    val h = host.lowercase()
    return AD_TRACKER_HOSTS.any { h == it || h.endsWith(".$it") }
}
