package com.opentorah.thaibible.ui.screen.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import com.opentorah.thaibible.ui.theme.ThemeMode
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.opentorah.thaibible.ui.components.ThemeToggleButton
import com.opentorah.thaibible.ui.components.VerseItem
import com.opentorah.thaibible.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    navController: NavController,
    viewModel: ReaderViewModel,
    showSidePanelToggle: Boolean = false,
    sidePanelVisible: Boolean = true,
    onToggleSidePanel: () -> Unit = {},
    onNavigateChapter: ((bookNo: Int, chapterNo: Int) -> Unit)? = null
) {
    val book by viewModel.book.collectAsStateWithLifecycle()
    val verses by viewModel.verses.collectAsStateWithLifecycle()
    val chapterCount by viewModel.chapterCount.collectAsStateWithLifecycle()
    val pinnedVerseNos by viewModel.pinnedVerseNos.collectAsStateWithLifecycle()
    val selectionMode by viewModel.selectionMode.collectAsStateWithLifecycle()
    val selectedVerses by viewModel.selectedVerses.collectAsStateWithLifecycle()
    val fontSizeSp by viewModel.fontSizeSp.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Scroll to highlighted verse when arriving from search/pin navigation
    LaunchedEffect(verses, viewModel.highlightVerse) {
        if (verses.isNotEmpty() && viewModel.highlightVerse != null && viewModel.highlightVerse > 0) {
            val index = verses.indexOfFirst { it.verseNo == viewModel.highlightVerse }
            if (index >= 0) listState.animateScrollToItem(index)
        }
    }

    val title = "${book?.bookName ?: ""} ${viewModel.chapterNo}"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (selectionMode) {
                        IconButton(onClick = { viewModel.cancelSelection() }) {
                            Icon(Icons.Filled.Close, contentDescription = "ยกเลิก")
                        }
                    } else if (showSidePanelToggle) {
                        IconButton(onClick = onToggleSidePanel) {
                            Icon(
                                if (sidePanelVisible) Icons.AutoMirrored.Filled.MenuOpen
                                else Icons.Default.Menu,
                                contentDescription = if (sidePanelVisible) "ซ่อนแผง" else "แสดงแผง"
                            )
                        }
                    } else {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "กลับ")
                        }
                    }
                },
                actions = {
                    if (!selectionMode) {
                        ThemeToggleButton(themeMode = themeMode, onCycle = { viewModel.cycleThemeMode() })
                        IconButton(onClick = { viewModel.decreaseFontSize() }) {
                            Icon(Icons.Filled.TextDecrease, contentDescription = "ลดขนาดตัวอักษร")
                        }
                        IconButton(onClick = { viewModel.increaseFontSize() }) {
                            Icon(Icons.Filled.TextIncrease, contentDescription = "เพิ่มขนาดตัวอักษร")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (selectionMode) {
                // FAB-style bottom bar for confirming range pin
                BottomAppBar(
                    actions = {
                        Text(
                            text = "เลือก ${selectedVerses.size} ข้อ",
                            modifier = Modifier.padding(start = 16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            text = { Text("บุ๊คมาร์คช่วงนี้") },
                            icon = { Icon(Icons.Filled.BookmarkAdd, contentDescription = null) },
                            onClick = { viewModel.confirmRangePin() }
                        )
                    }
                )
            } else {
                // Prev / Next chapter navigation
                BottomAppBar {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                val prevChapter = viewModel.chapterNo - 1
                                if (onNavigateChapter != null) {
                                    onNavigateChapter(viewModel.bookNo, prevChapter)
                                } else {
                                    val route = Screen.Reader.createRoute(viewModel.bookNo, prevChapter)
                                    val currentId = navController.currentBackStackEntry?.destination?.id
                                    if (currentId != null) {
                                        navController.navigate(route) { popUpTo(currentId) { inclusive = true } }
                                    } else {
                                        navController.navigate(route)
                                    }
                                }
                            },
                            enabled = viewModel.chapterNo > 1
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = null)
                            Text("บทที่ ${viewModel.chapterNo - 1}")
                        }
                        TextButton(
                            onClick = {
                                val nextChapter = viewModel.chapterNo + 1
                                if (onNavigateChapter != null) {
                                    onNavigateChapter(viewModel.bookNo, nextChapter)
                                } else {
                                    val route = Screen.Reader.createRoute(viewModel.bookNo, nextChapter)
                                    val currentId = navController.currentBackStackEntry?.destination?.id
                                    if (currentId != null) {
                                        navController.navigate(route) { popUpTo(currentId) { inclusive = true } }
                                    } else {
                                        navController.navigate(route)
                                    }
                                }
                            },
                            enabled = chapterCount != Int.MAX_VALUE && viewModel.chapterNo < chapterCount
                        ) {
                            Text("บทที่ ${viewModel.chapterNo + 1}")
                            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                itemsIndexed(verses, key = { _, v -> v.verseNo }) { _, verse ->
                    VerseItem(
                        verse = verse,
                        isPinned = verse.verseNo in pinnedVerseNos,
                        isHighlighted = verse.verseNo == viewModel.highlightVerse,
                        isSelected = verse.verseNo in selectedVerses,
                        inSelectionMode = selectionMode,
                        fontSizeSp = fontSizeSp,
                        onPinToggle = { viewModel.togglePin(verse.verseNo) },
                        onLongPress = { viewModel.onLongPressVerse(verse.verseNo) },
                        onTapInSelectionMode = { viewModel.onTapVerseInSelectionMode(verse.verseNo) }
                    )
                }
            }
        }
    }
}
