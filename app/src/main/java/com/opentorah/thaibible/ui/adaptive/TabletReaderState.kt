package com.opentorah.thaibible.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class TabletReaderState {
    var bookNo by mutableIntStateOf(1)
        private set
    var chapterNo by mutableIntStateOf(1)
        private set
    var highlightVerse: Int? by mutableStateOf(null)
        private set
    var sidePanelVisible by mutableStateOf(true)
        private set
    var bookmarkPanelVisible by mutableStateOf(false)
        private set
    var searchSheetVisible by mutableStateOf(false)
        private set

    fun selectBook(newBookNo: Int) {
        if (bookNo != newBookNo) {
            bookNo = newBookNo
            chapterNo = 1
            highlightVerse = null
        }
    }

    fun selectChapter(newChapterNo: Int, highlight: Int? = null) {
        chapterNo = newChapterNo
        highlightVerse = highlight
    }

    fun navigateToPin(pinBookNo: Int, pinChapterNo: Int, pinVerseStart: Int) {
        if (bookNo != pinBookNo) {
            bookNo = pinBookNo
        }
        chapterNo = pinChapterNo
        highlightVerse = pinVerseStart
        bookmarkPanelVisible = false
    }

    fun navigateToSearchResult(resultBookNo: Int, resultChapterNo: Int, resultVerseNo: Int) {
        if (bookNo != resultBookNo) {
            bookNo = resultBookNo
        }
        chapterNo = resultChapterNo
        highlightVerse = resultVerseNo
        searchSheetVisible = false
    }

    fun toggleSidePanel() {
        sidePanelVisible = !sidePanelVisible
        if (sidePanelVisible) bookmarkPanelVisible = false
    }

    fun toggleBookmarkPanel() {
        bookmarkPanelVisible = !bookmarkPanelVisible
        if (bookmarkPanelVisible) sidePanelVisible = false
    }

    fun toggleSearchSheet() {
        searchSheetVisible = !searchSheetVisible
    }

    fun dismissSearchSheet() {
        searchSheetVisible = false
    }
}

@Composable
fun rememberTabletReaderState(): TabletReaderState = remember { TabletReaderState() }
