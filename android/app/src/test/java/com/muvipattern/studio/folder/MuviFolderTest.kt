package com.muvipattern.studio.folder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MuviFolderTest {
    private val now = "2026-10-13T10:00:00Z"

    @Test fun createBuildsTheDesktopLayoutAndOpensCleanly() {
        val fake = FakeFolderAccess()
        val json = MuviFolders.create(fake, "lib1", "rep1", now)
        assertEquals(FolderJson(1, "lib1", "rep1", now), json)
        for (dir in listOf("Music", "Videos", "Downloads", ".muvi/actors", ".muvi/ops", ".muvi/checkpoints", ".muvi/art", ".muvi/trash")) {
            assertTrue(dir, fake.stat(dir)?.isDirectory == true)
        }
        assertEquals(MuviFolders.README_TEXT, fake.read(".muvi/README.txt").toString(Charsets.UTF_8))
        assertEquals(0, fake.read(".muvi/.nomedia").size)
        assertEquals("{\n  \"format\": 1,\n  \"libraryId\": \"lib1\",\n  \"replicaId\": \"rep1\",\n  \"createdAt\": \"$now\"\n}", fake.read(".muvi/folder.json").toString(Charsets.UTF_8))
        val opened = MuviFolders.open(fake) as OpenFolderResult.Ok
        assertEquals(json, opened.folder)
        assertEquals(false, opened.readOnly)
        assertTrue(runCatching { MuviFolders.create(fake, "lib1", "rep1", now) }.exceptionOrNull() is IllegalStateException)
    }

    @Test fun openRecognisesMissingCorruptAndNewerFormats() {
        val fake = FakeFolderAccess()
        assertEquals(OpenFolderResult.NotAMuviFolder, MuviFolders.open(fake))
        fake.replace(MuviFolders.FOLDER_JSON, "{oops".toByteArray())
        assertEquals(OpenFolderResult.Corrupt, MuviFolders.open(fake))
        fake.replace(MuviFolders.FOLDER_JSON, "{\"format\":0,\"libraryId\":\"a\",\"replicaId\":\"b\",\"createdAt\":\"c\"}".toByteArray())
        assertEquals(OpenFolderResult.Corrupt, MuviFolders.open(fake))
        fake.replace(MuviFolders.FOLDER_JSON, "{\"format\":1,\"libraryId\":\"\",\"replicaId\":\"b\",\"createdAt\":\"c\"}".toByteArray())
        assertEquals(OpenFolderResult.Corrupt, MuviFolders.open(fake))
        fake.replace(MuviFolders.FOLDER_JSON, "{\"format\":3,\"libraryId\":\"a\",\"replicaId\":\"b\",\"createdAt\":\"c\"}".toByteArray())
        val newer = MuviFolders.open(fake) as OpenFolderResult.Ok
        assertTrue(newer.readOnly)
        // a BOM is tolerated, as on the desktop
        fake.replace(MuviFolders.FOLDER_JSON, ("﻿" + MuviFolders.folderJsonText(FolderJson(1, "a", "b", "c"))).toByteArray())
        assertEquals(FolderJson(1, "a", "b", "c"), (MuviFolders.open(fake) as OpenFolderResult.Ok).folder)
    }

    @Test fun providerFailuresAreNeverReadAsNotAMuviFolder() {
        val fake = FakeFolderAccess()
        MuviFolders.create(fake, "lib1", "rep1", now)
        fake.failWith = FolderError.NeedsAccess("revoked")
        assertTrue(runCatching { MuviFolders.open(fake) }.exceptionOrNull() is FolderError.NeedsAccess)
        fake.failWith = FolderError.Unavailable("card out")
        assertTrue(runCatching { MuviFolders.open(fake) }.exceptionOrNull() is FolderError.Unavailable)
    }

    @Test fun aCutShortSwitchLeavesTheOldFileReadable() {
        val fake = FakeFolderAccess()
        val json = MuviFolders.create(fake, "lib1", "rep1", now)
        fake.files[".muvi/folder.json.ab12cd34.old"] = fake.files.remove(MuviFolders.FOLDER_JSON)!!
        assertEquals(json, (MuviFolders.open(fake) as OpenFolderResult.Ok).folder)
    }

    @Test fun aCopiedFolderIsDetectedAndGetsItsOwnReplica() {
        val fake = FakeFolderAccess()
        val json = MuviFolders.create(fake, "lib1", "rep1", now)
        assertEquals(ReplicaCheck.Ok, MuviFolders.checkReplica(json, "tree://a", emptyMap()))
        assertEquals(ReplicaCheck.Ok, MuviFolders.checkReplica(json, "tree://a", mapOf("rep1" to "tree://a")))
        assertEquals(ReplicaCheck.Cloned, MuviFolders.checkReplica(json, "tree://b", mapOf("rep1" to "tree://a")))
        val updated = MuviFolders.reassignReplica(fake, json, "rep2", now)
        assertEquals("rep2", updated.replicaId)
        assertEquals(updated, (MuviFolders.open(fake) as OpenFolderResult.Ok).folder)
        assertTrue(fake.read(".muvi/actors/clone-rep2.json").toString(Charsets.UTF_8).contains("\"previousReplicaId\": \"rep1\""))
    }
}
