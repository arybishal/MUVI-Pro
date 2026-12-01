package com.muvipattern.studio.core

import java.io.File

internal actual fun fixturesRoot(): String? = System.getProperty("muvi.fixtures")

internal actual fun commonMainRoot(): String? = System.getProperty("muvi.commonMain")

internal actual fun readTextFile(path: String): String = File(path).readText(Charsets.UTF_8)

internal actual fun listDirectory(path: String): List<DirEntry> =
    (File(path).listFiles() ?: throw IllegalStateException("Cannot list $path")).map { DirEntry(it.name, it.isDirectory) }
