package com.opentorah.thaibible.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opentorah.thaibible.data.bible.entity.Book
import com.opentorah.thaibible.data.repository.BibleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(private val repo: BibleRepository) : ViewModel() {
    val otBooks: StateFlow<List<Book>> = repo.getOldTestamentBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ntBooks: StateFlow<List<Book>> = repo.getNewTestamentBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
