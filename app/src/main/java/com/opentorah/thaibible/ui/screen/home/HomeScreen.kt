package com.opentorah.thaibible.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.opentorah.thaibible.data.bible.entity.Book
import com.opentorah.thaibible.ui.components.BookListItem
import com.opentorah.thaibible.ui.components.ThemeToggleButton
import com.opentorah.thaibible.ui.navigation.Screen
import com.opentorah.thaibible.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel,
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit
) {
    val otBooks by viewModel.otBooks.collectAsStateWithLifecycle()
    val ntBooks by viewModel.ntBooks.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("พระคัมภีร์") },
                scrollBehavior = scrollBehavior,
                actions = { ThemeToggleButton(themeMode = themeMode, onCycle = onCycleTheme) }
            )
        }
    ) { innerPadding ->
        BookListPane(
            otBooks = otBooks,
            ntBooks = ntBooks,
            modifier = Modifier.padding(innerPadding),
            onBookSelected = { book ->
                navController.navigate(Screen.ChapterSelect.createRoute(book.bookNo))
            }
        )
    }
}

@Composable
fun BookListPane(
    otBooks: List<Book>,
    ntBooks: List<Book>,
    onBookSelected: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("พระคัมภีร์ทานัก") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("พันธสัญญารื้อฟื้นใหม่") }
            )
        }
        val books = if (selectedTab == 0) otBooks else ntBooks
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(books, key = { it.bookNo }) { book ->
                BookListItem(book = book, onClick = { onBookSelected(book) })
            }
        }
    }
}
