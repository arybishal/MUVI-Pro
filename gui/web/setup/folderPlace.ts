// Where a picked folder puts the Muvi folder (first start, setup and Change location). The rule is the shared core's
// (core/spaces/Folders.kt), the same on both apps: a folder named Muvi, or one that already is a Muvi folder, is used
// as it is; any other folder, a drive or an empty folder included, gets a "Muvi" folder inside it.
import {muviFolderFor, muviInside} from '../../shared/core/spaces'

export {muviInside}

/** The last part of a Windows or POSIX path ("" for a drive root). */
export function folderName(path: string): string {
  const trimmed = path.replace(/[\\/]+$/, '')
  if (/^[A-Za-z]:$/.test(trimmed)) return ''
  return trimmed.split(/[\\/]/).pop() ?? ''
}

/** A drive or volume root: C:\, F:, \\server\share, or /. */
export function isDriveRoot(path: string): boolean {
  if (/^[A-Za-z]:[\\/]*$/.test(path) || /^\/+$/.test(path)) return true
  return /^\\\\[^\\]+\\[^\\]+\\?$/.test(path)
}

/** What the folder check knows about the picked folder itself. */
export type PickedFolder = {exists: boolean; empty: boolean; isMuviFolder: boolean}

/** The Muvi folder path for a folder the person picked. */
export const placeFor = (picked: string, found: PickedFolder): string => muviFolderFor(picked, found.isMuviFolder)
