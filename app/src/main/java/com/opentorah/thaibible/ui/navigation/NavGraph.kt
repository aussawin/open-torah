package com.opentorah.thaibible.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import com.opentorah.thaibible.App
import com.opentorah.thaibible.di.viewModelFactory
import com.opentorah.thaibible.ui.screen.chapter.ChapterSelectScreen
import com.opentorah.thaibible.ui.screen.chapter.ChapterSelectViewModel
import com.opentorah.thaibible.ui.screen.home.HomeScreen
import com.opentorah.thaibible.ui.screen.home.HomeViewModel
import com.opentorah.thaibible.ui.screen.pins.PinsScreen
import com.opentorah.thaibible.ui.screen.pins.PinsViewModel
import com.opentorah.thaibible.ui.screen.reader.ReaderScreen
import com.opentorah.thaibible.ui.screen.reader.ReaderViewModel
import com.opentorah.thaibible.ui.screen.search.SearchScreen
import com.opentorah.thaibible.ui.screen.search.SearchViewModel
import com.opentorah.thaibible.ui.theme.ThemeMode

@Composable
fun NavGraph(
    navController: NavHostController,
    themeMode: ThemeMode? = null,
    onCycleTheme: (() -> Unit)? = null
) {
    val app = LocalContext.current.applicationContext as App
    val internalThemeMode by app.userPreferences.themeMode.collectAsStateWithLifecycle(
        initialValue = ThemeMode.NORMAL
    )
    val scope = rememberCoroutineScope()
    val resolvedThemeMode = themeMode ?: internalThemeMode
    val resolvedCycleTheme: () -> Unit = onCycleTheme ?: {
        scope.launch { app.userPreferences.cycleThemeMode(internalThemeMode) }
    }

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel(
                factory = viewModelFactory { HomeViewModel(app.bibleRepository) }
            )
            HomeScreen(navController = navController, viewModel = viewModel, themeMode = resolvedThemeMode, onCycleTheme = resolvedCycleTheme)
        }

        composable(
            route = Screen.ChapterSelect.route,
            arguments = listOf(navArgument("bookNo") { type = NavType.IntType })
        ) { backStack ->
            val bookNo = backStack.arguments?.getInt("bookNo") ?: run {
                navController.popBackStack(); return@composable
            }
            val viewModel: ChapterSelectViewModel = viewModel(
                key = "chapter-$bookNo",
                factory = viewModelFactory { ChapterSelectViewModel(bookNo, app.bibleRepository) }
            )
            ChapterSelectScreen(navController = navController, viewModel = viewModel, themeMode = resolvedThemeMode, onCycleTheme = resolvedCycleTheme)
        }

        composable(
            route = Screen.Reader.route,
            arguments = listOf(
                navArgument("bookNo") { type = NavType.IntType },
                navArgument("chapterNo") { type = NavType.IntType },
                navArgument("highlightVerse") { type = NavType.IntType; defaultValue = -1 }
            )
        ) { backStack ->
            val args = backStack.arguments
            val bookNo = args?.getInt("bookNo") ?: run {
                navController.popBackStack(); return@composable
            }
            val chapterNo = args.getInt("chapterNo").takeIf { it > 0 } ?: run {
                navController.popBackStack(); return@composable
            }
            val highlightVerse = args.getInt("highlightVerse").takeIf { it >= 0 }
            val viewModel: ReaderViewModel = viewModel(
                key = "reader-$bookNo-$chapterNo",
                factory = viewModelFactory {
                    ReaderViewModel(bookNo, chapterNo, highlightVerse, app.bibleRepository, app.pinRepository, app.userPreferences)
                }
            )
            ReaderScreen(navController = navController, viewModel = viewModel)
        }

        composable(Screen.Search.route) {
            val viewModel: SearchViewModel = viewModel(
                factory = viewModelFactory { SearchViewModel(app.bibleRepository) }
            )
            SearchScreen(navController = navController, viewModel = viewModel, themeMode = resolvedThemeMode, onCycleTheme = resolvedCycleTheme)
        }

        composable(Screen.Pins.route) {
            val viewModel: PinsViewModel = viewModel(
                factory = viewModelFactory { PinsViewModel(app.pinRepository) }
            )
            PinsScreen(navController = navController, viewModel = viewModel, themeMode = resolvedThemeMode, onCycleTheme = resolvedCycleTheme)
        }
    }
}

