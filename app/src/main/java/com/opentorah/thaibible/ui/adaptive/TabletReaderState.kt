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

    fun toggleSidePanel() {
        sidePanelVisible = !sidePanelVisible
    }
}

@Composable
fun rememberTabletReaderState(): TabletReaderState = remember { TabletReaderState() }
