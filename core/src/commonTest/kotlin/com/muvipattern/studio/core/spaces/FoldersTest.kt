package com.muvipattern.studio.core.spaces

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FoldersTest {
    @Test fun builtInSpacesKeepTheirFolderNamesAndOwnSpacesUseASafeName() {
        assertEquals("Downloads", defaultFolderName("downloads", "My downloads"))
        assertEquals("Music", defaultFolderName("music", "Songs"))
        assertEquals("Videos", defaultFolderName("videos", "Films"))
        assertEquals("Watch later", defaultFolderName("space-1", "  Watch later  "))
        assertEquals("AC_DC_ live", defaultFolderName("space-2", "AC/DC: live"))
        assertEquals("hidden", defaultFolderName("space-3", "..hidden. "))
        assertEquals("Space", defaultFolderName("space-4", "  "))
    }

    @Test fun theDefaultFolderSitsInsideTheRootWithItsSeparator() {
        assertEquals("F:\\Muvi\\Music", defaultSpaceFolder("F:\\Muvi\\", "music", "Music"))
        assertEquals("primary:Muvi/Podcasts", defaultSpaceFolder("primary:Muvi", "space-9", "Podcasts"))
    }

    @Test fun inAFolderIgnoresSeparatorsAndCaseButNotSimilarNames() {
        assertTrue(isInFolder("F:\\Muvi", "f:/muvi/Music/a.mp3"))
        assertTrue(isInFolder("F:\\Muvi\\", "F:\\Muvi"))
        assertFalse(isInFolder("F:\\Muvi", "F:\\Muvi2\\a.mp3"))
        assertFalse(isInFolder("F:\\Muvi\\Music", "F:\\Muvi\\a.mp3"))
    }

    @Test fun aPickedFolderGetsAMuviFolderInsideUnlessItIsOne() {
        assertEquals("F:\\test\\Muvi", muviFolderFor("F:\\test", false))
        assertEquals("D:\\New folder\\Muvi", muviFolderFor("D:\\New folder", false))
        assertEquals("F:\\Muvi", muviFolderFor("F:\\", false))
        assertEquals("F:\\Muvi", muviFolderFor("F:", false))
        assertEquals("\\\\nas\\media\\Muvi", muviFolderFor("\\\\nas\\media", false))
        assertEquals("/Muvi", muviFolderFor("/", false))
        assertEquals("F:\\muvi", muviFolderFor("F:\\muvi", false))
        assertEquals("E:\\Backup\\Library", muviFolderFor("E:\\Backup\\Library", true))
        assertEquals("primary:Music/Muvi", muviFolderFor("primary:Music", false))
    }

    @Test fun aPathFollowsItsMovedFolder() {
        assertEquals("F:\\test\\Muvi\\Music\\rr\\Dune.mp3", movedPath("F:\\Muvi", "F:\\test\\Muvi", "F:\\Muvi\\Music\\rr\\Dune.mp3"))
        assertEquals("D:\\Muvi\\a.mp3", movedPath("f:\\muvi\\", "D:\\Muvi\\", "F:/Muvi/a.mp3"))
        assertEquals("D:\\Muvi", movedPath("F:\\Muvi", "D:\\Muvi", "F:\\Muvi"))
        assertEquals("primary:Muvi/Music/a.mp3", movedPath("F:\\Muvi", "primary:Muvi", "F:\\Muvi\\Music\\a.mp3"))
        assertNull(movedPath("F:\\Muvi", "D:\\Muvi", "F:\\Muvi2\\a.mp3"))
    }

    @Test fun aMoveIntoOrAboveTheFolderIsRefused() {
        assertEquals("The new place cannot be inside your Muvi folder.", folderMoveProblem("F:\\Muvi", "F:\\Muvi\\Moved"))
        assertEquals("Choose a folder that is not above your Muvi folder.", folderMoveProblem("F:\\Media\\Muvi", "F:\\Media"))
        assertNull(folderMoveProblem("F:\\Muvi", "D:\\Muvi"))
    }
}
