package com.muvipattern.studio.devicemusic

/**
 * Placeholder SAF custom-folder scanner for Device Music.
 * Custom SAF folder scanning returns empty results until SAF tree traversal is wired.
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
        onProgress(0)
        return ScanResult(seen = 0, added = 0, changed = 0, adopted = 0, removed = 0)
    }
}
