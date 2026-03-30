package com.opentorah.thaibible.ui.screen.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opentorah.thaibible.data.bible.entity.Book
import com.opentorah.thaibible.data.bible.entity.Verse
import com.opentorah.thaibible.data.preferences.UserPreferences
import com.opentorah.thaibible.data.repository.BibleRepository
import com.opentorah.thaibible.data.repository.PinRepository
import com.opentorah.thaibible.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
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

    // All pinned verse numbers for this chapter as a flat set
    val pinnedVerseNos: StateFlow<Set<Int>> = pinRepo.getAllPins()
        .map { pins ->
            pins.filter { it.bookNo == bookNo && it.chapterNo == chapterNo }
                .flatMap { (it.verseStart..it.verseEnd).toList() }
                .toSet()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Font size (persisted via DataStore)
    val fontSizeSp: StateFlow<Float> = userPreferences.fontSizeSp
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences.DEFAULT_FONT_SIZE)

    // Theme mode (persisted via DataStore)
    val themeMode: StateFlow<ThemeMode> = userPreferences.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.NORMAL)

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode

    private val _selectedVerses = MutableStateFlow<Set<Int>>(emptySet())
    val selectedVerses: StateFlow<Set<Int>> = _selectedVerses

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

    fun onLongPressVerse(verseNo: Int) {
        _selectionMode.value = true
        _selectedVerses.value = setOf(verseNo)
    }

    fun onTapVerseInSelectionMode(verseNo: Int) {
        val first = _selectedVerses.value.minOrNull() ?: verseNo
        _selectedVerses.value = (minOf(first, verseNo)..maxOf(first, verseNo)).toSet()
    }

    fun confirmRangePin() {
        val selected = _selectedVerses.value
        if (selected.isNotEmpty()) {
            viewModelScope.launch {
                pinRepo.pinRange(bookNo, chapterNo, selected.min(), selected.max())
            }
        }
        _selectionMode.value = false
        _selectedVerses.value = emptySet()
    }

    fun cancelSelection() {
        _selectionMode.value = false
        _selectedVerses.value = emptySet()
    }
}
