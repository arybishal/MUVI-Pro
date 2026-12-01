<div align="center">

<img src="assets/icons/icon.png" width="128" alt="MUVI-Pro">

# MUVI-Pro

**Local video, music, and media downloader and player for Android and Windows.**

Save videos, songs, playlists, and media from YouTube, YouTube Music, TikTok, Instagram, Facebook, Spotify links, Apple Music links, Deezer, SoundCloud, Bandcamp, and more. Runs locally on your device with no hosted backend.

[**Download Latest Release**](https://github.com/arybishal/MUVI-Pro/releases/latest) · [User Guide](docs/README.md) · [Contributing](CONTRIBUTING.md)

</div>

---

## Features

### Media Downloading & Queue Management
- Inspect single links, playlists, channels, albums, and photo posts with format and quality selection.
- Paged collection discovery with selective item queuing and parallel download workers.
- Pause, resume, cancel, retry, and automatic retry handling for interrupted transfers.
- Audio download quality profiles including Dolby Atmos, Hi-Res 24-bit/192 kHz FLAC, 24-bit/96 kHz FLAC, 16-bit/44.1 kHz CD Lossless, Standard 320 kbps, Data Saver 96 kbps, and YouTube Music streams.
- Optional synced lyrics (.lrc) and metadata/artwork embedding.
- Direct Android MediaStore publishing to Movies, Music, and Downloads folders.

### Music Player & Audio Processing
- Stream and play YouTube Music tracks and offline downloaded libraries with background playback, lockscreen controls, and Android Auto support.
- Mood and category discovery feeds (Podcasts, Workout, Energize, Feel Good, Relax, Party, Commute, Romance, Sad, Focus, Sleep) with playlist and song search.
- 15-band equalizer, AutoEQ headphone correction presets, loudness normalization (ReplayGain / LUFS), bit-perfect USB DAC output mode, system audio effects routing, playback speed control, sleep timer, and crossfade/AutoMix configuration.
- Millisecond-synchronized lyrics lookup with offline .lrc support and keep-screen-awake option.
- Listening statistics and play-count tracking.
- Collaborative listening sessions (Muvi Jam), Scrobblers (ListenBrainz token validation and submission, Libre.fm, Last.fm), YouTube account cookie sync, Spotify session/playlist import, and configurable music metadata sources.

### In-App Browser
- Multi-tab web browser with private/incognito tabs, bookmarks, browsing history, find-in-page, desktop site mode, dark web page mode, selectable search engines, and speed dial folders.
- Built-in ad and tracker blocking filter.
- Social media compatibility for TikTok, Instagram, and Facebook with app-redirect blocking (`onelink.me`, `app.link`, custom URL schemes).
- Automatic media stream detection and direct session-authenticated downloading tracked in the main downloads queue.

### Library, Sync & Updates
- Curated media spaces with custom folders, duplicate detection, tag editing, and playlist management.
- Home section visibility controls, excluded songs filtering, podcast shelf toggle, and playlist imports from YouTube Music, Spotify, Apple Music, and local files (CSV, TSV, M3U/M3U8, TXT).
- Device-to-device library pairing and remote playback.
- Automatic app and download-engine update checks with in-app release notes.

## Building from Source

Requires Git, Node.js 24+, and JDK 17+. Android builds require Android SDK 36 and build-tools 36.0.0.

```powershell
npm ci
npm run android:build -- --debug
```

Install onto a connected device or emulator via ADB:

```powershell
adb install -r android\app\build\outputs\apk\debug\app-debug.apk
```

## License

Licensed under the [MIT License](LICENSE). See [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) for bundled component notices.
