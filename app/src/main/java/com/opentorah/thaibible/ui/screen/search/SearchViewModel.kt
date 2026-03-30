package com.opentorah.thaibible.ui.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opentorah.thaibible.data.bible.dao.SearchResultTuple
import com.opentorah.thaibible.data.repository.BibleRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(private val repo: BibleRepository) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching

    val results: StateFlow<List<SearchResultTuple>> = _query
        .debounce(300)
        .onEach { _isSearching.value = it.length >= 2 }
        .filter { it.length >= 2 }
        .mapLatest { q ->
            // Strip U+200B zero-width spaces, then escape LIKE metacharacters (%, _, \)
            // so user input is treated as a literal string, not a wildcard pattern.
            val clean = q.replace("\u200B", "")
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_")
            if (clean.isBlank()) emptyList() else repo.search(clean)
        }
        .onEach { _isSearching.value = false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChanged(q: String) { _query.value = q }
    fun clearQuery() { _query.value = "" }
}
