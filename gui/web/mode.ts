// "Muvi mode": Muvi Complete (library and player) or Just downloads. It is the existing library on/off setting
// under a clearer name, so nothing new is stored in the settings file. The names come from the shared core.
import {useEffect} from 'react'
import {words} from '../shared/core/start'
import {readPreference, savePreference} from './prefs'
import {getMeta, updateSettings, useMeta} from './store'
import {useLibraryEnabled} from './library/libStore'

export type MuviMode = 'downloader' | 'full'

export const modeLabels: Record<MuviMode, string> = {
  downloader: words.downloads.title,
  full: words.complete.title,
}

/** Full mode shows Home, Search, Library and the player; Just downloads shows only Downloads, Activity and Settings. */
export const useMuviMode = (): MuviMode => (useLibraryEnabled() ? 'full' : 'downloader')
export const useFullMode = () => useLibraryEnabled()

export async function setMuviMode(mode: MuviMode) {
  if (!getMeta().settings.library) return
  await updateSettings({library: {enabled: mode === 'full'}})
}

// The start pages ask before the Muvi folder (and so the settings) exists: the answer waits here until the app is ready.
const startModeKey = 'muvi-start-mode'
const isMode = (value: unknown): value is MuviMode => value === 'full' || value === 'downloader'

export const rememberStartMode = (mode: MuviMode) => savePreference(startModeKey, mode)

/** Saves the start pages' answer once they are done (`phase` is the storage phase) and the settings are there, then forgets it. */
export function useApplyStartMode(phase: string | undefined) {
  const meta = useMeta()
  const ready = meta.ready && !!meta.settings.library && phase === 'ready'
  useEffect(() => {
    if (!ready) return
    const mode = readPreference<MuviMode | null>(startModeKey, null, (value) => value === null || isMode(value))
    if (!mode) return
    savePreference(startModeKey, null)
    void setMuviMode(mode)
  }, [ready])
}
