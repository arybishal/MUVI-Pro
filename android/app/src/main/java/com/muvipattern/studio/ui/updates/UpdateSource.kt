package com.muvipattern.studio.ui.updates

import android.content.Context
import com.muvipattern.studio.AppUpdates
import com.muvipattern.studio.UpdateChannel
import com.muvipattern.studio.UpdateRelease
import com.muvipattern.studio.UpdateSnapshot
import com.muvipattern.studio.MuviApplication
import java.io.File

/**
 * What the UI needs from the app updater. [AppUpdates] is the production implementation and keeps its API as-is;
 * tests and the debug fixture path supply their own.
 */
interface UpdateSource {
    val currentVersion: String
    fun snapshot(): UpdateSnapshot
    fun check()
    fun download()
    fun cancel()
    fun installFile(): File
    /** The channel this source checks. Sources without channels (fixtures) stay on stable. */
    val channel: UpdateChannel get() = UpdateChannel.STABLE
    /** Sets the channel at startup without checking. */
    fun applyChannel(next: UpdateChannel) {}
    /** Switches channel; a fresh check follows. */
    fun switchChannel(next: UpdateChannel) {}
    /** Release notes bundled at build time for the installed version. */
    fun installedNotes(context: Context): String
    /** The swipeable What's new pages bundled for the installed version; empty keeps the plain notes sheet. */
    fun installedPages(context: Context): List<WhatsNewPage> = WhatsNewPages.bundled(context, com.muvipattern.studio.BuildConfig.VERSION_NAME)
    /** The picture of one page, or null when it is missing. Called off the main thread. */
    fun pagePicture(context: Context, id: String): androidx.compose.ui.graphics.ImageBitmap? = WhatsNewPages.picture(context, id)
}

class AppUpdatesSource(private val updates: AppUpdates) : UpdateSource {
    override val currentVersion get() = updates.currentVersion
    override fun snapshot() = updates.snapshot()
    override fun check() = updates.check()
    override fun download() = updates.download()
    override fun cancel() = updates.cancel()
    override fun installFile() = updates.installFile()
    override val channel get() = updates.channel
    override fun applyChannel(next: UpdateChannel) = updates.applyChannel(next)
    override fun switchChannel(next: UpdateChannel) = updates.switchChannel(next)
    override fun installedNotes(context: Context) = com.muvipattern.studio.ui.settings.ReleaseNotes.bundledNotes(context)
}

fun productionUpdates(context: Context): UpdateSource = AppUpdatesSource((context.applicationContext as MuviApplication).updates)

/** True when a newer release is known (available, downloading or ready to install). */
fun UpdateSnapshot.hasUpdate(current: String): Boolean =
    phase in setOf("available", "downloading", "ready") && version.isNotEmpty() && isNewer(version, current)

fun isNewer(candidate: String, current: String): Boolean = runCatching { UpdateRelease.newer(candidate, current) }.getOrDefault(false)

/** The shared rule (core): the running version is newer than the last one whose notes were seen; no stored version is a fresh install. */
fun whatsNewDue(seen: String?, current: String): Boolean = com.muvipattern.studio.core.versions.Releases.whatsNewDue(seen, current)
