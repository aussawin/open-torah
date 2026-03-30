package com.opentorah.thaibible.ui.adaptive

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.opentorah.thaibible.App
import com.opentorah.thaibible.di.viewModelFactory
import com.opentorah.thaibible.ui.screen.chapter.ChapterGridPane
import com.opentorah.thaibible.ui.screen.chapter.ChapterSelectViewModel
import com.opentorah.thaibible.ui.screen.home.BookListPane
import com.opentorah.thaibible.ui.screen.home.HomeViewModel

/**
 * Combined book list (top) + chapter grid (bottom) panel for 2-pane tablet layout.
 * Tapping a book updates [state.bookNo]; tapping a chapter calls [state.selectChapter].
 */
@Composable
fun BookChapterPane(state: TabletReaderState, modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as App

    val homeViewModel: HomeViewModel = viewModel(
        key = "tablet-home",
        factory = viewModelFactory { HomeViewModel(app.bibleRepository) }
    )
    val chapterViewModel: ChapterSelectViewModel = viewModel(
        key = "tablet-chapter-${state.bookNo}",
        factory = viewModelFactory { ChapterSelectViewModel(state.bookNo, app.bibleRepository) }
    )

    val otBooks by homeViewModel.otBooks.collectAsStateWithLifecycle()
    val ntBooks by homeViewModel.ntBooks.collectAsStateWithLifecycle()
    val chapters by chapterViewModel.chapters.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BookListPane(
                otBooks = otBooks,
                ntBooks = ntBooks,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onBookSelected = { book -> state.selectBook(book.bookNo) }
            )
            HorizontalDivider()
            ChapterGridPane(
                chapters = chapters,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onChapterSelected = { chapter -> state.selectChapter(chapter.chapterNo) }
            )
        }
    }
}
