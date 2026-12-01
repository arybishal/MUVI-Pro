package com.muvipattern.studio.ui.player

import android.content.Context
import android.net.Uri
import com.muvipattern.studio.LyricsLookup
import com.muvipattern.studio.SubtitleFile
import com.muvipattern.studio.core.lyrics.LyricsQuery
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import java.util.Locale

internal object SubtitleAutoFetcher {
    /**
     * Searches and downloads subtitles automatically into [context.cacheDir]/subtitles/:
     * 1. If [sourceUrl] is present, asks YoutubeDL for manual or auto-generated English/available subtitles (.vtt/.srt).
     * 2. Otherwise (or if none found), queries LRCLIB by [title] and converts synced LRC lines to WebVTT.
     */
    fun fetch(
        context: Context,
        title: String,
        sourceUrl: String?,
        durationSec: Double? = null,
    ): SubtitleFile? {
        val dir = File(context.cacheDir, "subtitles").apply { mkdirs() }
        if (!sourceUrl.isNullOrBlank()) {
            val fromSource = fetchWithEngine(dir, sourceUrl)
            if (fromSource != null) return fromSource
        }
        val cleanTitle = title.trim()
        if (cleanTitle.isNotEmpty()) {
            val fromLyrics = fetchFromLrclib(dir, cleanTitle, durationSec)
            if (fromLyrics != null) return fromLyrics
        }
        return null
    }

    private fun fetchWithEngine(dir: File, sourceUrl: String): SubtitleFile? {
        val outDir = File(dir, "auto_${System.currentTimeMillis()}").apply { mkdirs() }
        return runCatching {
            val req = YoutubeDLRequest(sourceUrl).apply {
                addOption("--skip-download")
                addOption("--write-subs")
                addOption("--write-auto-subs")
                addOption("--sub-langs", "en.*,en")
                addOption("--sub-format", "vtt/srt/best")
                addOption("--no-playlist")
                addOption("-o", File(outDir, "sub.%(ext)s").absolutePath)
            }
            YoutubeDL.getInstance().execute(req, null, null)
            val found = outDir.listFiles()
                ?.filter { it.isFile && it.extension.lowercase(Locale.ROOT) in setOf("vtt", "srt", "ass", "ssa") && it.length() > 0L }
                ?.sortedByDescending { it.extension.equals("vtt", ignoreCase = true) }
                ?.firstOrNull()
                ?: return null
            val mime = when (found.extension.lowercase(Locale.ROOT)) {
                "srt" -> "application/x-subrip"
                "ass", "ssa" -> "text/x-ssa"
                else -> "text/vtt"
            }
            SubtitleFile(
                uri = Uri.fromFile(found).toString(),
                language = "en",
                label = "Auto subtitle",
                mimeType = mime,
            )
        }.getOrNull()
    }

    private fun fetchFromLrclib(dir: File, title: String, durationSec: Double?): SubtitleFile? {
        val parts = title.split(" - ", limit = 2)
        val artist = if (parts.size == 2) parts[0].trim() else title
        val track = if (parts.size == 2) parts[1].trim() else title
        val answer = LyricsLookup.search(LyricsQuery(title = track, artist = artist, duration = durationSec))
        val raw = answer.text ?: return null
        val lrcRegex = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?](.*)""")
        val synced = raw.lines().mapNotNull { line ->
            val m = lrcRegex.find(line) ?: return@mapNotNull null
            val min = m.groupValues[1].toLong()
            val sec = m.groupValues[2].toLong()
            val frac = m.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0L
            val text = m.groupValues[4].trim()
            if (text.isEmpty()) null else ((min * 60 + sec) * 1000 + frac) to text
        }
        if (synced.isEmpty()) return null

        val vtt = buildString {
            appendLine("WEBVTT")
            appendLine()
            synced.forEachIndexed { index, (start, text) ->
                val nextStart = synced.getOrNull(index + 1)?.first
                val end = (nextStart ?: (start + 4_000L)).coerceAtLeast(start + 1_000L)
                appendLine("${formatVtt(start)} --> ${formatVtt(end)}")
                appendLine(text)
                appendLine()
            }
        }
        val target = File(dir, "auto_${System.currentTimeMillis()}.vtt")
        target.writeText(vtt, Charsets.UTF_8)
        return SubtitleFile(
            uri = Uri.fromFile(target).toString(),
            language = null,
            label = "Auto subtitle",
            mimeType = "text/vtt",
        )
    }

    private fun formatVtt(ms: Long): String {
        val total = ms.coerceAtLeast(0L)
        val hours = total / 3_600_000
        val minutes = (total % 3_600_000) / 60_000
        val seconds = (total % 60_000) / 1_000
        val millis = total % 1_000
        return String.format(Locale.ROOT, "%02d:%02d:%02d.%03d", hours, minutes, seconds, millis)
    }
}
