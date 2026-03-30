package com.opentorah.thaibible.ui.screen.chapter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opentorah.thaibible.data.bible.entity.Book
import com.opentorah.thaibible.data.bible.entity.Chapter
import com.opentorah.thaibible.data.repository.BibleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class ChapterSelectViewModel(
    private val bookNo: Int,
    private val repo: BibleRepository
) : ViewModel() {
    val book: StateFlow<Book?> = flow { emit(repo.getBook(bookNo)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val chapters: StateFlow<List<Chapter>> = repo.getChapters(bookNo)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
