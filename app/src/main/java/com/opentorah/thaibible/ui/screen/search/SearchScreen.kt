package com.opentorah.thaibible.ui.screen.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.opentorah.thaibible.ui.components.SearchResultItem
import com.opentorah.thaibible.ui.components.ThemeToggleButton
import com.opentorah.thaibible.ui.navigation.Screen
import com.opentorah.thaibible.ui.theme.ThemeMode

import com.opentorah.thaibible.data.bible.dao.SearchResultTuple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel,
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ค้นหา") },
                actions = { ThemeToggleButton(themeMode = themeMode, onCycle = onCycleTheme) }
            )
        }
    ) { innerPadding ->
        SearchContent(
            query = query,
            onQueryChanged = viewModel::onQueryChanged,
            onClearQuery = viewModel::clearQuery,
            results = results,
            isSearching = isSearching,
            onResultClick = { result ->
                navController.navigate(
                    Screen.Reader.createRoute(result.bookNo, result.chapterNo, highlightVerse = result.verseNo)
                )
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// Stateless search content — reused in both SearchScreen (phone) and tablet search bottom sheet
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchContent(
    query: String,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit,
    results: List<SearchResultTuple>,
    isSearching: Boolean,
    onResultClick: (SearchResultTuple) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TextField(
            value = query,
            onValueChange = onQueryChanged,
            placeholder = { Text("ค้นหาข้อพระคัมภีร์…") },
            singleLine = true,
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = onClearQuery) {
                        Icon(Icons.Default.Clear, contentDescription = "ล้าง")
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                isSearching -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                results.isEmpty() && query.length >= 2 -> {
                    Text(
                        text = "ไม่พบผลลัพธ์",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(results, key = { "${it.bookNo}-${it.chapterNo}-${it.verseNo}" }) { result ->
                            SearchResultItem(
                                result = result,
                                query = query,
                                onClick = { onResultClick(result) }
                            )
                        }
                    }
                }
            }
        }
    }
}
