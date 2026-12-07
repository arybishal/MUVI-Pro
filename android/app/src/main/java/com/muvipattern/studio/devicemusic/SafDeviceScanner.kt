package com.muvipattern.studio.devicemusic

import android.net.Uri
import android.provider.DocumentsContract
import com.muvipattern.studio.core.devicemusic.DeviceMusic

/**
 * Scans user-selected SAF directory trees (`content://...`) in place for audio files.
 */
internal object SafDeviceScanner {
    fun scan(
        platform: DeviceMusicPlatform,
        store: DeviceStore,
        customFolders: List<String>,
        leftOut: List<String>,
        known: DeviceScanner.Known,
        onProgress: (Int) -> Unit = {},
    ): ScanResult {
        val androidPlatform = platform as? AndroidDeviceMusicPlatform ?: run {
            onProgress(0)
            return ScanResult(seen = 0, added = 0, changed = 0, adopted = 0, removed = 0)
        }
        if (customFolders.isEmpty()) {
            onProgress(0)
            return ScanResult(seen = 0, added = 0, changed = 0, adopted = 0, removed = 0)
        }
        val cr = androidPlatform.context.contentResolver
        val gen = store.nextGeneration()
        var seen = 0; var added = 0; var changed = 0; var adopted = 0
        val proj = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
        for (folderUriStr in customFolders) {
            val treeUri = runCatching { Uri.parse(folderUriStr) }.getOrNull() ?: continue
            val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: continue
            val rootLabel = rootDocId.substringAfter(':', rootDocId).trim('/')
            val stack = ArrayDeque<Pair<String, String>>()
            stack.add(rootDocId to rootLabel)
            val discovered = ArrayList<DeviceFile>()
            while (stack.isNotEmpty()) {
                val (docId, rel) = stack.removeFirst()
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
                val dirs = ArrayList<Pair<String, String>>()
                val files = ArrayList<DeviceFile>()
                var hasNomedia = false
                try {
                    cr.query(childrenUri, proj, null, null, null)?.use { c ->
                        while (c.moveToNext()) {
                            val childId = c.getString(0) ?: continue
                            val name = c.getString(1) ?: continue
                            if (name == ".nomedia") { hasNomedia = true; break }
                            if (name.startsWith('.')) continue
                            val mime = c.getString(2) ?: ""
                            if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                                dirs += childId to (if (rel.isEmpty()) name else "$rel/$name")
                            } else if (mime.startsWith("audio/") || name.substringAfterLast('.', "").lowercase() in setOf("mp3", "m4a", "aac", "opus", "ogg", "flac", "wav")) {
                                val size = if (c.isNull(3)) 0L else c.getLong(3)
                                val mtime = if (c.isNull(4)) 0L else c.getLong(4) / 1000L
                                val uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId).toString()
                                val title = name.substringBeforeLast('.', name)
                                files += DeviceFile(
                                    volume = "saf", mediaId = childId.hashCode().toLong(), uri = uri,
                                    relativePath = if (rel.isEmpty()) "" else "$rel/", displayName = name,
                                    title = title, artist = "", album = "", albumArtist = "", durationMs = 0L,
                                    track = 0, year = 0, size = size, dateModified = mtime, dateAdded = mtime,
                                    mime = mime, isMusic = true, isRingtone = false, isNotification = false, isAlarm = false, isPodcast = false,
                                )
                            }
                        }
                    }
                } catch (_: Exception) {
                    continue
                }
                if (!hasNomedia) {
                    discovered.addAll(files)
                    stack.addAll(dirs)
                }
            }
            if (discovered.isNotEmpty()) {
                store.transaction {
                    val usable = discovered.filter { !known.skips(it) && DeviceMusic.include(it.audioRow(), emptyList()) }
                    store.noteFolders(usable.map { it.relativePath.trimEnd('/') }.filter { it.isNotEmpty() }.toSet(), gen)
                    val listed = usable.filter { !DeviceMusic.leftOutFolder(it.relativePath, leftOut) }
                    val before = store.known(listed.map { it.id })
                    val unchanged = ArrayList<String>()
                    for (f in listed) {
                        val old = before[f.id]
                        when {
                            old != null && old.modified == f.dateModified && old.size == f.size -> unchanged += f.id
                            old != null -> { store.upsert(f, gen); changed++ }
                            store.adopt(f.id, f, gen) -> { store.upsert(f, gen); adopted++ }
                            else -> { store.upsert(f, gen); added++ }
                        }
                    }
                    store.touch(unchanged, gen)
                    seen += listed.size
                }
                onProgress(seen)
            }
        }
        val removed = store.transaction { store.sweep(gen) }
        return ScanResult(seen, added, changed, adopted, removed)
    }
}
