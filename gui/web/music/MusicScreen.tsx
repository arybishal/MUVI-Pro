import {useEffect, useMemo, useState} from 'react'
import {formatDuration, relativeTime} from '../format'
import {isSong, useLibrary} from '../library/libStore'
import {smartItems} from '../library/model'
import {playQueue} from '../player/playerStore'
import {PageHeader} from '../shell/PageHeader'
import {PageToolbar} from '../shell/PageToolbar'
import {Button, EmptyState} from '../ui/controls'
import {Icon} from '../ui/Icon'
import {Art} from '../library/Art'
import {PlayerOptions, SeekBar, Transport, VolumeControl} from '../player/NowPlaying'
import {LyricsPanel, QueuePanel} from '../player/full/lyricsQueue'
import {usePlayer, useTime} from '../player/playerStore'
import {useLibItem} from '../library/libStore'
import {toggleNowPlaying, toggleLyrics, usePanels} from '../player/panels'

type MusicView = 'player' | 'songs' | 'lyrics' | 'queue'

export function MusicScreen() {
  const lib = useLibrary()
  const panels = usePanels()
  const [view, setView] = useState<MusicView>('player')
  const songs = useMemo(() => smartItems(lib.snapshot.items, 'music').filter(isSong), [lib.snapshot.items])
  const currentId = usePlayer((s) => s.currentId)
  const current = useLibItem(currentId)
  const playing = usePlayer((s) => s.playing)
  const error = usePlayer((s) => s.error)

  useEffect(() => {
    if (!currentId && songs.length > 0) setView('songs')
  }, [currentId, songs.length])

  return (
    <div className="screen music-screen">
      <PageHeader
        title="Music"
        caption="Play your saved music with queue, lyrics, equalizer, and playback controls."
        actions={
          songs.length > 0 ? (
            <>
              <Button variant="primary" icon="play" onClick={() => playQueue(songs.map((s) => s.id))}>Play all</Button>
              <Button icon="shuffle" onClick={() => playQueue(songs.map((s) => s.id), undefined, {shuffle: true})}>Shuffle</Button>
            </>
          ) : undefined
        }
      />

      <PageToolbar
        label="Music views"
        left={
          <div className="chips" role="group" aria-label="Music sections">
            {(['player', 'songs', 'lyrics', 'queue'] as MusicView[]).map((id) => (
              <button key={id} type="button" className={`chip${view === id ? ' on' : ''}`} aria-pressed={view === id} onClick={() => setView(id)}>
                {id === 'player' ? 'Now playing' : id.charAt(0).toUpperCase() + id.slice(1)}
              </button>
            ))}
          </div>
        }
      />

      {view === 'player' && (
        <section className="music-player-card">
          {current ? (
            <div className="music-now">
              <div className="music-cover">
                <Art id={current.id} hasArt={current.hasArt} kind="audio" label={current.title} size={48} />
              </div>
              <div className="music-meta">
                <div>
                  <div className="music-title" title={current.title}>{current.title}</div>
                  <div className="music-sub" title={current.artist || current.albumArtist || current.album || 'Unknown artist'}>
                    {current.artist || current.albumArtist || current.album || 'Unknown artist'}
                  </div>
                  {current.album && <div className="muted small">{current.album}{current.year ? ` • ${current.year}` : ''}</div>}
                </div>
                <Transport large />
                <SeekBar />
                <div className="music-controls">
                  <VolumeControl />
                  <PlayerOptions />
                  <Button size="sm" variant={panels.lyrics ? 'primary' : 'secondary'} icon="lyrics" onClick={toggleLyrics}>Lyrics</Button>
                  <Button size="sm" variant={panels.nowPlaying ? 'primary' : 'secondary'} icon="queue" onClick={toggleNowPlaying}>Queue panel</Button>
                </div>
                {error && error.id === current.id && <div className="error-text" role="alert">{error.message}</div>}
              </div>
            </div>
          ) : (
            <EmptyState icon="music" title="No music playing">
              {songs.length > 0 ? <Button variant="primary" icon="play" onClick={() => playQueue(songs.map((s) => s.id))}>Play all songs</Button> : <span>Download or import songs to start listening.</span>}
            </EmptyState>
          )}
        </section>
      )}

      {view === 'songs' && (
        <section className="music-panel">
          {songs.length === 0 ? (
            <EmptyState icon="music" title="No songs in your library">Music you download or import will appear here.</EmptyState>
          ) : (
            <div className="music-list" role="list" aria-label="Songs">
              {songs.map((song) => {
                const active = song.id === currentId
                return (
                  <button
                    key={song.id}
                    type="button"
                    role="listitem"
                    className={`music-row${active ? ' is-active' : ''}`}
                    onClick={() => playQueue(songs.map((s) => s.id), song.id)}
                  >
                    <span className="music-row-art">
                      <Art id={song.id} hasArt={song.hasArt} kind="audio" label={song.title} size={18} />
                    </span>
                    <span style={{minWidth: 0}}>
                      <span className="music-row-title">{song.title}</span>
                      <span className="music-row-sub">{[song.artist || song.albumArtist, song.album].filter(Boolean).join(' • ') || 'Unknown artist'}</span>
                    </span>
                    <span className="muted small tabular">{formatDuration(song.duration) || ''}</span>
                  </button>
                )
              })}
            </div>
          )}
        </section>
      )}

      {view === 'lyrics' && (
        <section className="music-panel">
          {current ? <LyricsPanel id={current.id} /> : <EmptyState icon="lyrics" title="Play a song to see lyrics" />}
        </section>
      )}

      {view === 'queue' && (
        <section className="music-panel">
          {current ? <QueuePanel /> : <EmptyState icon="queue" title="Your queue is empty" />}
        </section>
      )}
    </div>
  )
}
