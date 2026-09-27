package com.opentorah.thaibible.ui.adaptive

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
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
import com.opentorah.thaibible.ui.screen.pins.PinsListContent
import com.opentorah.thaibible.ui.screen.pins.PinsViewModel
import com.opentorah.thaibible.ui.screen.reader.ReaderScreen
import com.opentorah.thaibible.ui.screen.reader.ReaderViewModel
import com.opentorah.thaibible.ui.screen.search.SearchContent
import com.opentorah.thaibible.ui.screen.search.SearchViewModel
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
        Box(
            modifier = Modifier
                .weight(1f)
                .consumeWindowInsets(WindowInsets.navigationBars)
        ) {
            NavGraph(navController = navController, themeMode = themeMode, onCycleTheme = onCycleTheme)
        }
        BottomNavBar(navController = navController, currentRoute = currentRoute)
    }
}

// ─── Two pane (medium tablet) — BookChapter panel | Reader ────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TwoPaneLayout(themeMode: ThemeMode, onCycleTheme: () -> Unit) {
    val app = LocalContext.current.applicationContext as App
    val state = rememberTabletReaderState()
    val pinsViewModel: PinsViewModel = viewModel(
        key = "2pane-pins",
        factory = viewModelFactory { PinsViewModel(app.pinRepository) }
    )
    val searchViewModel: SearchViewModel = viewModel(
        key = "2pane-search",
        factory = viewModelFactory { SearchViewModel(app.bibleRepository) }
    )
    val pins by pinsViewModel.pins.collectAsStateWithLifecycle()
    val searchQuery by searchViewModel.query.collectAsStateWithLifecycle()
    val searchResults by searchViewModel.results.collectAsStateWithLifecycle()
    val isSearching by searchViewModel.isSearching.collectAsStateWithLifecycle()
    val screenHeightDp = LocalConfiguration.current.screenHeightDp.dp

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
         Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val leftPanelFullWidth = maxWidth * 0.35f
                val rightPanelFullWidth = maxWidth * 0.35f
                val animatedLeftWidth by animateDpAsState(
                    targetValue = if (state.sidePanelVisible) leftPanelFullWidth else 0.dp,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "twoPanelLeftWidth"
                )
                val animatedRightWidth by animateDpAsState(
                    targetValue = if (state.bookmarkPanelVisible) rightPanelFullWidth else 0.dp,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "twoPanelRightWidth"
                )
                val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left: book/chapter panel
                    Box(
                        modifier = Modifier
                            .width(animatedLeftWidth)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        Row(
                            modifier = Modifier
                                .width(leftPanelFullWidth)
                                .fillMaxHeight()
                                .offset(x = animatedLeftWidth - leftPanelFullWidth)
                        ) {
                            BookChapterPane(
                                state = state,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                                    .padding(statusBarPadding)
                            )
                            VerticalDivider()
                        }
                    }
                    // Centre: reader
                    TabletReaderPane(
                        app = app,
                        state = state,
                        themeMode = themeMode,
                        onCycleTheme = onCycleTheme,
                        showSidePanelToggle = true,
                        showBookmarkToggle = true,
                        showSearchToggle = true,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    // Right: bookmark panel
                    Box(
                        modifier = Modifier
                            .width(animatedRightWidth)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        Row(
                            modifier = Modifier
                                .width(rightPanelFullWidth)
                                .fillMaxHeight()
                                .offset(x = animatedRightWidth - rightPanelFullWidth)
                        ) {
                            VerticalDivider()
                            Surface(
                                modifier = Modifier.weight(1f).fillMaxHeight()
                                    .padding(statusBarPadding),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                PinsListContent(
                                    pins = pins,
                                    onDelete = { pinsViewModel.deletePin(it) },
                                    onItemClick = { pin ->
                                        state.navigateToPin(pin.bookNo, pin.chapterNo, pin.verseStart)
                                    },
                                    onColorChange = { pin, color -> pinsViewModel.updatePinColor(pin.id, color) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Search bottom sheet
    if (state.searchSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { state.dismissSearchSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            SearchContent(
                query = searchQuery,
                onQueryChanged = searchViewModel::onQueryChanged,
                onClearQuery = searchViewModel::clearQuery,
                results = searchResults,
                isSearching = isSearching,
                onResultClick = { result ->
                    state.navigateToSearchResult(result.bookNo, result.chapterNo, result.verseNo)
                },
                modifier = Modifier.heightIn(max = screenHeightDp * 0.75f)
            )
        }
    }
}

// ─── Three pane (expanded tablet) — Books | Chapters | Reader ─────────────────

@OptIn(ExperimentalMaterial3Api::class)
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
    val pinsViewModel: PinsViewModel = viewModel(
        key = "3pane-pins",
        factory = viewModelFactory { PinsViewModel(app.pinRepository) }
    )
    val searchViewModel: SearchViewModel = viewModel(
        key = "3pane-search",
        factory = viewModelFactory { SearchViewModel(app.bibleRepository) }
    )

    val otBooks by homeViewModel.otBooks.collectAsStateWithLifecycle()
    val ntBooks by homeViewModel.ntBooks.collectAsStateWithLifecycle()
    val chapters by chapterViewModel.chapters.collectAsStateWithLifecycle()
    val pins by pinsViewModel.pins.collectAsStateWithLifecycle()
    val searchQuery by searchViewModel.query.collectAsStateWithLifecycle()
    val searchResults by searchViewModel.results.collectAsStateWithLifecycle()
    val isSearching by searchViewModel.isSearching.collectAsStateWithLifecycle()
    val screenHeightDp = LocalConfiguration.current.screenHeightDp.dp

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
         Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val leftPanelFullWidth = maxWidth * 0.45f
                val rightPanelFullWidth = maxWidth * 0.30f
                val animatedLeftWidth by animateDpAsState(
                    targetValue = if (state.sidePanelVisible) leftPanelFullWidth else 0.dp,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "threePanelLeftWidth"
                )
                val animatedRightWidth by animateDpAsState(
                    targetValue = if (state.bookmarkPanelVisible) rightPanelFullWidth else 0.dp,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "threePanelRightWidth"
                )
                val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left: books + chapters panel
                    Box(
                        modifier = Modifier
                            .width(animatedLeftWidth)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        Row(
                            modifier = Modifier
                                .width(leftPanelFullWidth)
                                .fillMaxHeight()
                                .offset(x = animatedLeftWidth - leftPanelFullWidth)
                        ) {
                            Surface(
                                modifier = Modifier.weight(0.55f).fillMaxHeight()
                                    .padding(statusBarPadding),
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
                                modifier = Modifier.weight(0.45f).fillMaxHeight()
                                    .padding(statusBarPadding),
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
                    // Centre: reader
                    TabletReaderPane(
                        app = app,
                        state = state,
                        themeMode = themeMode,
                        onCycleTheme = onCycleTheme,
                        showSidePanelToggle = true,
                        showBookmarkToggle = true,
                        showSearchToggle = true,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    // Right: bookmark panel
                    Box(
                        modifier = Modifier
                            .width(animatedRightWidth)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        Row(
                            modifier = Modifier
                                .width(rightPanelFullWidth)
                                .fillMaxHeight()
                                .offset(x = animatedRightWidth - rightPanelFullWidth)
                        ) {
                            VerticalDivider()
                            Surface(
                                modifier = Modifier.weight(1f).fillMaxHeight()
                                    .padding(statusBarPadding),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                PinsListContent(
                                    pins = pins,
                                    onDelete = { pinsViewModel.deletePin(it) },
                                    onItemClick = { pin ->
                                        state.navigateToPin(pin.bookNo, pin.chapterNo, pin.verseStart)
                                    },
                                    onColorChange = { pin, color -> pinsViewModel.updatePinColor(pin.id, color) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Search bottom sheet
    if (state.searchSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { state.dismissSearchSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            SearchContent(
                query = searchQuery,
                onQueryChanged = searchViewModel::onQueryChanged,
                onClearQuery = searchViewModel::clearQuery,
                results = searchResults,
                isSearching = isSearching,
                onResultClick = { result ->
                    state.navigateToSearchResult(result.bookNo, result.chapterNo, result.verseNo)
                },
                modifier = Modifier.heightIn(max = screenHeightDp * 0.75f)
            )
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
    showBookmarkToggle: Boolean = false,
    showSearchToggle: Boolean = false,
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
            showBookmarkToggle = showBookmarkToggle,
            bookmarkPanelVisible = state.bookmarkPanelVisible,
            onToggleBookmarkPanel = { state.toggleBookmarkPanel() },
            showSearchToggle = showSearchToggle,
            onToggleSearch = { state.toggleSearchSheet() },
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

