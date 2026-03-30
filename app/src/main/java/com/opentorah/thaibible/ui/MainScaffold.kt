package com.opentorah.thaibible.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.opentorah.thaibible.ui.navigation.NavGraph
import com.opentorah.thaibible.ui.navigation.Screen

private enum class BottomNavTab(
    val label: String,
    val icon: ImageVector,
    val route: String
) {
    Read("อ่าน", Icons.AutoMirrored.Filled.MenuBook, Screen.Home.route),
    Search("ค้นหา", Icons.Default.Search, Screen.Search.route),
    Pins("บุ๊คมาร์ค", Icons.Default.Bookmark, Screen.Pins.route)
}

@Composable
fun MainScaffold() {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    // Column layout avoids nested-Scaffold padding issues: each screen's own Scaffold
    // handles the top area, while this Column cleanly separates content from the bottom nav.
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            NavGraph(navController = navController)
        }
        NavigationBar {
            BottomNavTab.entries.forEach { tab ->
                NavigationBarItem(
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = { Text(tab.label) },
                    selected = currentRoute == tab.route,
                    onClick = {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
