package com.opentorah.thaibible.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")

    object ChapterSelect : Screen("chapter/{bookNo}") {
        fun createRoute(bookNo: Int) = "chapter/$bookNo"
    }

    object Reader : Screen("reader/{bookNo}/{chapterNo}?highlightVerse={highlightVerse}") {
        fun createRoute(bookNo: Int, chapterNo: Int, highlightVerse: Int? = null): String {
            val base = "reader/$bookNo/$chapterNo"
            return if (highlightVerse != null) "$base?highlightVerse=$highlightVerse" else base
        }
    }

    object Search : Screen("search")

    object Pins : Screen("pins")
}
