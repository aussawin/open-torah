package com.opentorah.thaibible.ui.adaptive

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.opentorah.thaibible.App
import com.opentorah.thaibible.di.viewModelFactory
import com.opentorah.thaibible.ui.navigation.NavGraph
import com.opentorah.thaibible.ui.navigation.Screen
import com.opentorah.thaibible.ui.screen.chapter.ChapterGridPane
import com.opentorah.thaibible.ui.screen.chapter.ChapterSelectViewModel
import com.opentorah.thaibible.ui.screen.home.BookListPane
import com.opentorah.thaibible.ui.screen.home.HomeViewModel
import com.opentorah.thaibible.ui.screen.reader.ReaderScreen
import com.opentorah.thaibible.ui.screen.reader.ReaderViewModel
import com.opentorah.thaibible.ui.theme.ThemeMode

@Composable
fun AdaptiveScaffold(
    windowWidthSizeClass: WindowWidthSizeClass,
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit
) {
    when (windowWidthSizeClass) {
        WindowWidthSizeClass.Expanded -> ThreePaneLayout(themeMode, onCycleTheme)
        WindowWidthSizeClass.Medium   -> TwoPaneLayout(themeMode, onCycleTheme)
        else                          -> SinglePaneLayout(themeMode, onCycleTheme)
    }
}

// ─── Single pane (phone) ──────────────────────────────────────────────────────

@Composable
private fun SinglePaneLayout(themeMode: ThemeMode, onCycleTheme: () -> Unit) {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            NavGraph(navController = navController, themeMode = themeMode, onCycleTheme = onCycleTheme)
        }
        BottomNavBar(navController = navController, currentRoute = currentRoute)
    }
}

// ─── Two pane (medium tablet) — BookChapter panel | Reader ────────────────────

@Composable
private fun TwoPaneLayout(themeMode: ThemeMode, onCycleTheme: () -> Unit) {
    val app = LocalContext.current.applicationContext as App
    val state = rememberTabletReaderState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val panelFullWidth = maxWidth * 0.35f
                val animatedPanelWidth by animateDpAsState(
                    targetValue = if (state.sidePanelVisible) panelFullWidth else 0.dp,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "twoPanelWidth"
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .width(animatedPanelWidth)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        Row(
                            modifier = Modifier
                                .width(panelFullWidth)
                                .fillMaxHeight()
                                .offset(x = animatedPanelWidth - panelFullWidth)
                        ) {
                            BookChapterPane(
                                state = state,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            VerticalDivider()
                        }
                    }
                    TabletReaderPane(
                        app = app,
                        state = state,
                        themeMode = themeMode,
                        onCycleTheme = onCycleTheme,
                        showSidePanelToggle = true,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

// ─── Three pane (expanded tablet) — Books | Chapters | Reader ─────────────────

@Composable
private fun ThreePaneLayout(themeMode: ThemeMode, onCycleTheme: () -> Unit) {
    val app = LocalContext.current.applicationContext as App
    val state = rememberTabletReaderState()

    val homeViewModel: HomeViewModel = viewModel(
        key = "3pane-home",
        factory = viewModelFactory { HomeViewModel(app.bibleRepository) }
    )
    val chapterViewModel: ChapterSelectViewModel = viewModel(
        key = "3pane-chapter-${state.bookNo}",
        factory = viewModelFactory { ChapterSelectViewModel(state.bookNo, app.bibleRepository) }
    )

    val otBooks by homeViewModel.otBooks.collectAsStateWithLifecycle()
    val ntBooks by homeViewModel.ntBooks.collectAsStateWithLifecycle()
    val chapters by chapterViewModel.chapters.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val panelFullWidth = maxWidth * 0.45f  // books ~25% + chapters ~20% of total
                val animatedPanelWidth by animateDpAsState(
                    targetValue = if (state.sidePanelVisible) panelFullWidth else 0.dp,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "threePanelWidth"
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .width(animatedPanelWidth)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        Row(
                            modifier = Modifier
                                .width(panelFullWidth)
                                .fillMaxHeight()
                                .offset(x = animatedPanelWidth - panelFullWidth)
                        ) {
                            Surface(
                                modifier = Modifier.weight(0.55f).fillMaxHeight(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                BookListPane(
                                    otBooks = otBooks,
                                    ntBooks = ntBooks,
                                    modifier = Modifier.fillMaxSize(),
                                    onBookSelected = { book -> state.selectBook(book.bookNo) }
                                )
                            }
                            VerticalDivider()
                            Surface(
                                modifier = Modifier.weight(0.45f).fillMaxHeight(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                ChapterGridPane(
                                    chapters = chapters,
                                    modifier = Modifier.fillMaxSize(),
                                    onChapterSelected = { chapter -> state.selectChapter(chapter.chapterNo) }
                                )
                            }
                            VerticalDivider()
                        }
                    }
                    TabletReaderPane(
                        app = app,
                        state = state,
                        themeMode = themeMode,
                        onCycleTheme = onCycleTheme,
                        showSidePanelToggle = true,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

// ─── Shared: Reader pane driven by TabletReaderState ─────────────────────────

@Composable
private fun TabletReaderPane(
    app: App,
    state: TabletReaderState,
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit,
    showSidePanelToggle: Boolean = false,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val readerViewModel: ReaderViewModel = viewModel(
        key = "tablet-reader-${state.bookNo}-${state.chapterNo}",
        factory = viewModelFactory {
            ReaderViewModel(
                bookNo = state.bookNo,
                chapterNo = state.chapterNo,
                highlightVerse = state.highlightVerse,
                bibleRepo = app.bibleRepository,
                pinRepo = app.pinRepository,
                userPreferences = app.userPreferences
            )
        }
    )
    Box(modifier = modifier) {
        ReaderScreen(
            navController = navController,
            viewModel = readerViewModel,
            showSidePanelToggle = showSidePanelToggle,
            sidePanelVisible = state.sidePanelVisible,
            onToggleSidePanel = { state.toggleSidePanel() },
            onNavigateChapter = { _, chapterNo -> state.selectChapter(chapterNo) }
        )
    }
}

// ─── Shared: Bottom navigation bar ───────────────────────────────────────────

@Composable
private fun BottomNavBar(navController: NavController, currentRoute: String?) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "อ่าน") },
            label = { Text("อ่าน") },
            selected = currentRoute == Screen.Home.route,
            onClick = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true; restoreState = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Search, contentDescription = "ค้นหา") },
            label = { Text("ค้นหา") },
            selected = currentRoute == Screen.Search.route,
            onClick = {
                navController.navigate(Screen.Search.route) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true; restoreState = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Bookmark, contentDescription = "บุ๊คมาร์ค") },
            label = { Text("บุ๊คมาร์ค") },
            selected = currentRoute == Screen.Pins.route,
            onClick = {
                navController.navigate(Screen.Pins.route) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true; restoreState = true
                }
            }
        )
    }
}

