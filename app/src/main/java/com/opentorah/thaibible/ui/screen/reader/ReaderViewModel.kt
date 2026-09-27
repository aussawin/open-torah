package com.opentorah.thaibible.ui.screen.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opentorah.thaibible.data.bible.entity.Book
import com.opentorah.thaibible.data.bible.entity.Verse
import com.opentorah.thaibible.data.preferences.UserPreferences
import com.opentorah.thaibible.data.repository.BibleRepository
import com.opentorah.thaibible.data.repository.PinRepository
import com.opentorah.thaibible.ui.components.DEFAULT_PIN_COLOR
import com.opentorah.thaibible.ui.theme.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class ReaderViewModel(
    val bookNo: Int,
    val chapterNo: Int,
    val highlightVerse: Int?,
    private val bibleRepo: BibleRepository,
    private val pinRepo: PinRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    val book: StateFlow<Book?> = flow { emit(bibleRepo.getBook(bookNo)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val verses: StateFlow<List<Verse>> = bibleRepo.getVerses(bookNo, chapterNo)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chapterCount: StateFlow<Int> = flow {
        // Null means invalid bookNo — fall back to 0 so navigation is disabled rather than unbounded
        emit(bibleRepo.getChapterCount(bookNo) ?: 0)
    }
        // Use MAX_VALUE as placeholder so hasNextChapter is not falsely disabled while loading
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Int.MAX_VALUE)

    // Map of pinned verse number → color hex for this chapter
    val pinnedVerseColors: StateFlow<Map<Int, String>> = pinRepo.getAllPins()
        .map { pins ->
            val chapterPins = pins.filter { it.bookNo == bookNo && it.chapterNo == chapterNo }
            val map = mutableMapOf<Int, String>()
            for (pin in chapterPins) {
                for (v in pin.verseStart..pin.verseEnd) {
                    map[v] = pin.color
                }
            }
            map.toMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Font size (persisted via DataStore)
    val fontSizeSp: StateFlow<Float> = userPreferences.fontSizeSp
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences.DEFAULT_FONT_SIZE)

    // Theme mode (persisted via DataStore)
    val themeMode: StateFlow<ThemeMode> = userPreferences.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.NORMAL)

    val hasPrevChapter: Boolean get() = chapterNo > 1
    val hasNextChapter: Boolean get() = chapterNo < chapterCount.value

    fun cycleThemeMode() {
        viewModelScope.launch { userPreferences.cycleThemeMode(themeMode.value) }
    }

    fun increaseFontSize() {
        viewModelScope.launch { userPreferences.increaseFontSize() }
    }

    fun decreaseFontSize() {
        viewModelScope.launch { userPreferences.decreaseFontSize() }
    }

    fun togglePin(verseNo: Int) {
        viewModelScope.launch { pinRepo.togglePin(bookNo, chapterNo, verseNo) }
    }

    fun updatePinColor(verseNo: Int, colorHex: String) {
        viewModelScope.launch {
            val pin = pinRepo.findPinCoveringVerse(bookNo, chapterNo, verseNo)
            if (pin != null) {
                pinRepo.updatePinColor(pin.id, colorHex)
            }
        }
    }

    fun pinVerseWithColor(verseNo: Int, colorHex: String) {
        viewModelScope.launch { pinRepo.pinWithColor(bookNo, chapterNo, verseNo, colorHex) }
    }
}
