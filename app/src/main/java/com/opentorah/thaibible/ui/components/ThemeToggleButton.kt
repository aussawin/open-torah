package com.opentorah.thaibible.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import com.opentorah.thaibible.ui.theme.ThemeMode

@Composable
fun ThemeToggleButton(themeMode: ThemeMode, onCycle: () -> Unit) {
    IconButton(onClick = onCycle) {
        val (icon, desc) = when (themeMode) {
            ThemeMode.NORMAL -> Icons.Filled.LightMode to "โหมดปกติ"
            ThemeMode.SEPIA  -> Icons.Filled.LightMode to "โหมดซีเปีย"
            ThemeMode.DARK   -> Icons.Filled.DarkMode  to "โหมดมืด"
        }
        Icon(icon, contentDescription = desc)
    }
}
