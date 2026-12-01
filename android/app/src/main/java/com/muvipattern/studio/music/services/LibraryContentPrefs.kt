package com.muvipattern.studio.music.services

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

val ALL_HOME_SECTIONS = listOf(
    "Infinite Radio",
    "Quick Access",
    "Your Sound",
    "Quick Picks",
    "Recently Played",
    "Discover Shelves",
    "Listening Stats",
    "Podcasts",
)

data class LibraryContentState(
    val visibleSections: Set<String> = ALL_HOME_SECTIONS.toSet(),
    val excludedSongs: Set<String> = emptySet(),
    val showPodcasts: Boolean = true,
)

object LibraryContentStore {
    private var prefs: SharedPreferences? = null
    private val _state = MutableStateFlow(LibraryContentState())
    val state: StateFlow<LibraryContentState> = _state.asStateFlow()

    fun init(context: Context): LibraryContentState {
        if (prefs == null) {
            val sp = context.applicationContext.getSharedPreferences("muvi_library_content", Context.MODE_PRIVATE)
            prefs = sp
            val defaults = ALL_HOME_SECTIONS.toSet()
            _state.value = LibraryContentState(
                visibleSections = sp.getStringSet("visible_sections", defaults) ?: defaults,
                excludedSongs = sp.getStringSet("excluded_songs", emptySet()) ?: emptySet(),
                showPodcasts = sp.getBoolean("show_podcasts", true),
            )
        }
        return _state.value
    }

    fun update(context: Context, transform: (LibraryContentState) -> LibraryContentState) {
        init(context)
        _state.update { prev ->
            val next = transform(prev)
            prefs?.edit()?.apply {
                putStringSet("visible_sections", next.visibleSections)
                putStringSet("excluded_songs", next.excludedSongs)
                putBoolean("show_podcasts", next.showPodcasts)
            }?.apply()
            next
        }
    }
}
