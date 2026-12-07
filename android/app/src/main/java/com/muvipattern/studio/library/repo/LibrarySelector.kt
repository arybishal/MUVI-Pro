package com.muvipattern.studio.library.repo

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.muvipattern.studio.LibraryHost
import com.muvipattern.studio.folder.MuviFolders
import com.muvipattern.studio.folder.MuviStore
import com.muvipattern.studio.folder.OpenFolderResult
import com.muvipattern.studio.folder.ProfileStore
import com.muvipattern.studio.folder.SafFolderAccess
import com.muvipattern.studio.folder.sql.AndroidSqlHost
import com.muvipattern.studio.folder.sql.SqlMergeState
import android.util.Log
import com.muvipattern.studio.folder.StoreOptions
import com.muvipattern.studio.net.NetRuntime
import com.muvipattern.studio.net.StoreNetLibrary
import java.io.File
import java.io.InputStream
import java.util.UUID

/**
 * Decides which library the engine wires (dev-docs/plans/MUVI-FOLDER-ANDROID-SPEC.md section 1, `profiles.json`): with a profile
 * the library runs on its Muvi folder ([LibraryRepository]); without one the engine uses [com.muvipattern.studio.NoLibrary].
 */
internal object LibrarySelector {
    /** The repository for the current profile, or null when there is none (nothing is opened or read yet: [LibraryRepository.start] opens). */
    fun create(context: Context, host: LibraryHost, profiles: ProfileStore = ProfileStore(File(context.filesDir, "profiles.json")), forMigration: Boolean = false): LibraryRepository? {
        // while an earlier library is being brought over, the MediaStore library keeps running; only the setup itself opens the folder
        if (!forMigration && File(context.filesDir, "migration/active.json").isFile) return null
        // an unfinished combine or separate is settled before the profile is read: it decides which library this folder holds
        com.muvipattern.studio.merge.MergeRuntime.recoverBeforeOpen(context)
        // a move that was killed after its last check finishes switching the profile to the new place
        com.muvipattern.studio.move.MoveRecovery.beforeOpen(context)
        val profile = profiles.current() ?: return createLocal(context, host) {
            try { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() } catch (e: Exception) { "" }
        }
        val deviceDir = profiles.deviceDir(context.filesDir, profile.id)
        val appVersion = try { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() } catch (e: Exception) { "" }
        val tree = Uri.parse(profile.folderTreeUri)
        val statePath = File(deviceDir, "state/state.db").path
        val remembered = FolderIds(File(deviceDir, "folder-ids.json"))
        fun signerId() = (if (NetRuntime.available) NetRuntime.signer(context) else null)?.let { com.muvipattern.studio.core.net.deviceIdOf(it.spki) }
        fun newState(libraryId: String, replicaId: String) =
            // the merge state is SQLite next to the profile's device data: a cache of the segments, rebuilt when it does not fit
            SqlMergeState(statePath, libraryId, replicaId, signerId(), AndroidSqlHost()) { Log.w("MuviState", it) }
        // the state the early view opened, handed to the folder's open when the folder is the one remembered
        var early: LocalStart? = null
        return LibraryRepository(
            host = host,
            openLocal = {
                // nothing of the storage provider is asked here: the ids are the ones the folder had last time, the addresses are built
                // from the tree (as SafFolderAccess.documentUriFor builds them)
                val ids = remembered.read()?.takeIf { it.first == profile.libraryId && File(statePath).isFile }
                ids?.let { (libraryId, replicaId) ->
                    val rootId = android.provider.DocumentsContract.getTreeDocumentId(tree)
                    LocalStart(newState(libraryId, replicaId), replicaId, { path ->
                        android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, if (path.isEmpty()) rootId else "$rootId/$path").toString()
                    }).also { early = it }
                }
            },
            open = {
                val signer = if (NetRuntime.available) NetRuntime.signer(context) else null
                val access = SafFolderAccess.open(context.contentResolver, tree)
                val opened = MuviFolders.open(access) as? OpenFolderResult.Ok
                    ?: throw IllegalStateException("The MUVI folder could not be read. Pick it again in Storage.")
                val view = early?.takeIf { !it.dropped }
                val fits = view != null && view.replicaId == opened.folder.replicaId && remembered.read()?.first == opened.folder.libraryId
                // another folder than last time: the repository takes the early view down (closing its state) and opens again
                if (view != null && !fits) throw EarlyViewMismatch()
                val state = (if (fits) view?.state else null) ?: newState(opened.folder.libraryId, opened.folder.replicaId)
                remembered.write(opened.folder.libraryId, opened.folder.replicaId)
                Log.i("MuviState", state.probe())
                val store = MuviStore.open(
                    StoreOptions(
                        folder = access, libraryId = opened.folder.libraryId, actor = profile.actorId, deviceDir = deviceDir, outboxDir = File(deviceDir, "outbox"), state = state,
                        newId = { UUID.randomUUID().toString() }, readOnly = opened.readOnly, appVersion = appVersion, deviceName = Build.MODEL ?: "Android",
                        onRotate = { _, actor -> profiles.updateActor(profile.id, actor) }, layout = opened.folder.layout,
                        // the device key signs this device's segments (KFSEG 2) so paired devices can verify who wrote them
                        signer = signer,
                    ),
                ).get()
                if (NetRuntime.available) {
                    // the devices service serves and syncs the open library; it drops out by itself when the store closes
                    NetRuntime.register(StoreNetLibrary(opened.folder.libraryId, profile.name, access, store, state, opened.folder.replicaId, layout = opened.folder.layout))
                }
                RepositoryBackend(store, access, opened.folder.replicaId, state, uriFor = { path -> access.documentUriFor(path).toString() }).also { it.layout = opened.folder.layout }
            },
            deviceDir = deviceDir,
            imports = ResolverImports(context.contentResolver),
            linked = MediaStoreLinked(context),
            // the folder tree id is `primary:Muvi`: the part after the colon is where its files sit on the storage
            device = com.muvipattern.studio.devicemusic.AndroidDeviceMusicPlatform(context, android.provider.DocumentsContract.getTreeDocumentId(tree).substringAfter(':', "")),
        )
    }

    private fun createLocal(context: Context, host: LibraryHost, appVersionProvider: () -> String): LibraryRepository {
        val localRoot = File(context.filesDir, "local-library")
        val deviceDir = File(context.filesDir, "local-device").apply { mkdirs() }
        val statePath = File(deviceDir, "state/state.db").path
        val remembered = FolderIds(File(deviceDir, "folder-ids.json"))
        val localActorId = "local-device"
        fun signerId() = (if (NetRuntime.available) NetRuntime.signer(context) else null)?.let { com.muvipattern.studio.core.net.deviceIdOf(it.spki) }
        fun newState(libraryId: String, replicaId: String) =
            SqlMergeState(statePath, libraryId, replicaId, signerId(), AndroidSqlHost()) { Log.w("MuviState", it) }
        var early: LocalStart? = null
        return LibraryRepository(
            host = host,
            openLocal = {
                val ids = remembered.read()?.takeIf { File(statePath).isFile }
                ids?.let { (libraryId, replicaId) ->
                    LocalStart(newState(libraryId, replicaId), replicaId, { path ->
                        Uri.fromFile(File(localRoot, path)).toString()
                    }).also { early = it }
                }
            },
            open = {
                val signer = if (NetRuntime.available) NetRuntime.signer(context) else null
                val access = com.muvipattern.studio.copies.LocalDirAccess(localRoot)
                val opened = when (val res = MuviFolders.open(access)) {
                    is OpenFolderResult.Ok -> res.folder
                    else -> MuviFolders.create(access, UUID.randomUUID().toString(), UUID.randomUUID().toString(), java.time.Instant.now().toString())
                }
                val readOnly = (MuviFolders.open(access) as? OpenFolderResult.Ok)?.readOnly == true
                val view = early?.takeIf { !it.dropped }
                val fits = view != null && view.replicaId == opened.replicaId && remembered.read()?.first == opened.libraryId
                if (view != null && !fits) throw EarlyViewMismatch()
                val state = (if (fits) view?.state else null) ?: newState(opened.libraryId, opened.replicaId)
                remembered.write(opened.libraryId, opened.replicaId)
                val store = MuviStore.open(
                    StoreOptions(
                        folder = access, libraryId = opened.libraryId, actor = localActorId, deviceDir = deviceDir, outboxDir = File(deviceDir, "outbox"), state = state,
                        newId = { UUID.randomUUID().toString() }, readOnly = readOnly, appVersion = appVersionProvider(), deviceName = Build.MODEL ?: "Android",
                        onRotate = { _, _ -> }, layout = opened.layout, signer = signer,
                    ),
                ).get()
                RepositoryBackend(store, access, opened.replicaId, state, uriFor = { path -> Uri.fromFile(File(localRoot, path)).toString() }).also { it.layout = opened.layout }
            },
            deviceDir = deviceDir,
            imports = ResolverImports(context.contentResolver),
            linked = MediaStoreLinked(context),
            device = com.muvipattern.studio.devicemusic.AndroidDeviceMusicPlatform(context, ""),
        )
    }
}

/** The library and place ids of the profile's folder the last time it opened, so the next start can show the library before it opens. */
internal class FolderIds(private val file: File) {
    fun read(): Pair<String, String>? = try {
        val json = org.json.JSONObject(file.readText(Charsets.UTF_8))
        json.getString("libraryId") to json.getString("replicaId")
    } catch (e: Exception) {
        null
    }

    fun write(libraryId: String, replicaId: String) {
        if (read() == libraryId to replicaId) return
        try {
            file.parentFile?.mkdirs()
            val tmp = File(file.path + ".tmp")
            tmp.writeText(org.json.JSONObject().put("libraryId", libraryId).put("replicaId", replicaId).toString(), Charsets.UTF_8)
            if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
        } catch (e: Exception) { /* the next start waits for the folder, as before */ }
    }
}

/** Picked documents (`ACTION_OPEN_DOCUMENT` uris) read through the content resolver. */
internal class ResolverImports(private val cr: ContentResolver) : ImportSource {
    override fun open(uri: String): InputStream = cr.openInputStream(Uri.parse(uri)) ?: throw java.io.FileNotFoundException(uri)
    override fun displayName(uri: String): String =
        cr.query(Uri.parse(uri), arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null } ?: Uri.parse(uri).lastPathSegment.orEmpty()
    override fun mimeType(uri: String): String? = cr.getType(Uri.parse(uri))
    override fun linkLocator(uri: String): LinkedLocator? {
        val parsed = Uri.parse(uri)
        runCatching { cr.takePersistableUriPermission(parsed, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        MediaStoreLinked.statOf(cr, uri)?.let { return it }
        val name = displayName(uri)
        var size = 0L
        runCatching {
            cr.query(parsed, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) size = c.getLong(0)
            }
        }
        return LinkedLocator(uri, name, size, 0L, owned = false)
    }
}
