package com.muvipattern.studio.library.repo

import com.muvipattern.studio.ImportResult
import com.muvipattern.studio.LibraryItemKind
import com.muvipattern.studio.SpaceLogic
import com.muvipattern.studio.core.library.LibItem
import com.muvipattern.studio.core.library.LibraryMapping

/** Linked spaces: looking for the MediaStore files of linked items again, and what the screens are told about them. Inner state is reached through [RepoCore]. */
internal class RepoLinked(private val core: RepoCore) {
    /** Looks for the files of linked spaces. One that is gone is only marked missing (it stays in the library); with no way to tell, nothing is marked. */
    internal fun checkLinked() {
        val media = core.linked ?: return
        val located = linkedItemRows().mapNotNull { r -> core.locators.get(r.first)?.let { r.first to it.uri } }
        val present = if (located.isEmpty()) emptySet() else media.existing(located.map { it.second }) ?: return
        val gone = located.filter { it.second !in present }.mapTo(HashSet()) { it.first }
        if (gone != core.missingLinked) {
            core.missingLinked = gone
            runCatching { core.publish() }
        }
    }

    /** The items of linked spaces: id, placement and the app's id of their space. */
    private fun linkedItemRows(): List<Triple<String, String, String>> =
        core.rd().rows("SELECT id, place, space FROM lib_index WHERE substr(place, 1, 7) = 'linked:'").map { Triple(it[0] as String, it[1] as String, core.small.modelIds[it[2] as String] ?: (it[2] as String)) }

    /** How many items of linked spaces have no address on this device yet (a reinstall, or a folder opened from another phone). */
    internal fun linkedNeedingRelink(): Int = linkedItemRows().count { core.locators.get(it.first) == null } + core.missingLinked.size

    internal fun linkedReadable(): Boolean = core.linked?.canRead() == true

    /**
     * "Find linked files": looks the files of linked spaces up again in MediaStore by relative path and name, and, where this device still
     * knows them, by size and modified time too. Covers items with no address on this device and items whose file was not found.
     * Needs the media-read permission. Blocking.
     */
    internal fun relinkLinked(): RelinkReport {
        val media = core.linked ?: return RelinkReport(0, linkedNeedingRelink())
        val spaces = core.small.spaces.associateBy { it.id }
        val kinds = core.rd().rows("SELECT id, media FROM lib_index WHERE substr(place, 1, 7) = 'linked:'").associate { it[0] as String to it[1] as String }
        val wanted = HashMap<String, Pair<String, LinkedLocator?>>() // item id -> (key, what this device knew)
        for ((id, place, spaceId) in linkedItemRows()) {
            val known = core.locators.get(id)
            if (known != null && id !in core.missingLinked) continue
            val key = known?.path?.takeIf { it.isNotEmpty() } ?: run {
                val space = spaces[spaceId]?.toSpace() ?: return@run null
                val kind = LibraryItemKind.entries.firstOrNull { it.wire == kinds[id] } ?: LibraryItemKind.OTHER
                SpaceLogic.folderPath(com.muvipattern.studio.StorageRoot.of(kind), space, linkedSub(place)) + "/" + linkedName(place)
            }
            if (key != null) wanted[id] = key to known
        }
        if (wanted.isEmpty()) return RelinkReport(0, 0)
        val found = media.find(wanted.values.map { it.first })
        val matches = HashMap<String, LinkedLocator>()
        for ((id, ask) in wanted) {
            val hit = found[ask.first.lowercase()] ?: continue
            if (ask.second != null && !ask.second!!.sameFileAs(hit)) continue
            matches[id] = hit
        }
        core.locators.putAll(matches)
        core.missingLinked = core.missingLinked - matches.keys
        runCatching { core.publish() }
        return RelinkReport(matches.size, wanted.size - matches.size)
    }

    /**
     * Scans folder spaces with `scanFolder = true` in place (without copying or moving files).
     * Discovered media files are indexed as linked items with their relative subfolder path preserved.
     */
    internal fun scanSpacesInPlace() {
        val media = core.linked ?: return
        val spaces = core.small.spaces.filter { it.type == "folder" && it.scanFolder == true && it.folder.isNotBlank() }
        if (spaces.isEmpty()) return
        val existingLocators = core.locators.all()
        val knownUris = existingLocators.values.mapTo(HashSet()) { it.uri }
        val newItems = ArrayList<LibItem>()
        val newExtras = ArrayList<com.muvipattern.studio.core.library.OpDraft>()
        val newLocators = HashMap<String, LinkedLocator>()
        val now = core.now().toDouble()
        for (space in spaces) {
            val found = media.scanFolder(space.folder, space.ignore.orEmpty()) ?: continue
            for (file in found) {
                if (file.uri in knownUris) continue
                knownUris += file.uri
                val itemId = core.newId()
                val rel = if (file.relativeDir.isEmpty()) file.name else "${file.relativeDir}/${file.name}"
                val place = "$LINKED_PREFIX${space.id}/$rel"
                val title = file.name.substringBeforeLast('.', file.name)
                newItems += LibItem(id = itemId, space = space.id, place = place, addedAt = now, kind = file.kind, title = title)
                newExtras += LibraryMapping.reviseDraft(itemId, "uri:${file.uri}", file.size, emptyList())
                newLocators[itemId] = LinkedLocator(file.uri, file.path, file.size, file.mtime, owned = false)
            }
        }
        if (newItems.isNotEmpty()) {
            core.locators.putAll(newLocators)
            core.addItems(newItems, newExtras)
        }
    }

    /**
     * Links all media files inside a picked folder ([treeUri]) into [spaceId] in place, without copying or moving them.
     * Each discovered file keeps its original location and is indexed as a linked item.
     */
    internal fun linkFolder(treeUri: String, spaceId: String): ImportResult {
        val media = core.linked ?: return ImportResult(0, 0, 1, listOf("Media linking is not available."))
        val space = core.small.spaces.firstOrNull { it.id == spaceId || core.small.modelIds[it.id] == spaceId }
            ?: SpaceLogic.withDefaults(core.host.settings.value.library.spaces)
                .firstOrNull { it.id == spaceId }?.toLib()
            ?: return ImportResult(0, 0, 1, listOf("Space not found."))
        val found = media.scanFolder(treeUri, space.ignore.orEmpty())
            ?: return ImportResult(0, 0, 1, listOf("Could not read this folder."))
        val knownUris = core.locators.all().values.mapTo(HashSet()) { it.uri }
        val newItems = ArrayList<LibItem>()
        val newExtras = ArrayList<com.muvipattern.studio.core.library.OpDraft>()
        val newLocators = HashMap<String, LinkedLocator>()
        var duplicates = 0
        val now = core.now().toDouble()
        for (file in found) {
            if (file.uri in knownUris) {
                duplicates++
                continue
            }
            knownUris += file.uri
            val itemId = core.newId()
            val rel = if (file.relativeDir.isEmpty()) file.name else "${file.relativeDir}/${file.name}"
            val place = "$LINKED_PREFIX$spaceId/$rel"
            val title = file.name.substringBeforeLast('.', file.name)
            newItems += LibItem(id = itemId, space = spaceId, place = place, addedAt = now, kind = file.kind, title = title)
            newExtras += LibraryMapping.reviseDraft(itemId, "uri:${file.uri}", file.size, emptyList())
            newLocators[itemId] = LinkedLocator(file.uri, file.path, file.size, file.mtime, owned = false)
        }
        if (newItems.isNotEmpty()) {
            core.locators.putAll(newLocators)
            core.addItems(newItems, newExtras)
        }
        return ImportResult(newItems.size, duplicates, 0)
    }
}
