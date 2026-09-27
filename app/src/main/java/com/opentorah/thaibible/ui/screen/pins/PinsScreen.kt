package com.opentorah.thaibible.ui.screen.pins

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.opentorah.thaibible.data.repository.PinWithContext
import com.opentorah.thaibible.ui.components.ColorPickerDialog
import com.opentorah.thaibible.ui.components.ThemeToggleButton
import com.opentorah.thaibible.ui.components.hexToColor
import com.opentorah.thaibible.ui.navigation.Screen
import com.opentorah.thaibible.ui.theme.ThemeMode

import com.opentorah.thaibible.data.user.entity.Pin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinsScreen(
    navController: NavController,
    viewModel: PinsViewModel,
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit
) {
    val pins by viewModel.pins.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("บุ๊คมาร์ค") },
                actions = { ThemeToggleButton(themeMode = themeMode, onCycle = onCycleTheme) }
            )
        }
    ) { innerPadding ->
        PinsListContent(
            pins = pins,
            onDelete = { viewModel.deletePin(it) },
            onItemClick = { pin ->
                navController.navigate(
                    Screen.Reader.createRoute(pin.bookNo, pin.chapterNo, highlightVerse = pin.verseStart)
                )
            },
            onColorChange = { pin, color -> viewModel.updatePinColor(pin.id, color) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// Stateless bookmark list — reused in both PinsScreen (phone) and tablet bookmark panel
@Composable
fun PinsListContent(
    pins: List<PinWithContext>,
    onDelete: (Pin) -> Unit,
    onItemClick: (Pin) -> Unit,
    onColorChange: (Pin, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    if (pins.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "ยังไม่มีบุ๊คมาร์ค",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(pins, key = { it.pin.id }) { pinWithContext ->
                PinItem(
                    pinWithContext = pinWithContext,
                    onDelete = { onDelete(pinWithContext.pin) },
                    onClick = { onItemClick(pinWithContext.pin) },
                    onColorChange = { color -> onColorChange(pinWithContext.pin, color) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinItem(
    pinWithContext: PinWithContext,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    onColorChange: (String) -> Unit
) {
    val pin = pinWithContext.pin
    var showColorPicker by remember { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "ลบ",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onClick, onClickLabel = "เปิดบุ๊คมาร์ค")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color dot — tap to change color
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(hexToColor(pin.color))
                        .clickable { showColorPicker = true }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val verseRef = if (pin.verseStart == pin.verseEnd) {
                        "${pinWithContext.bookName} ${pin.chapterNo}:${pin.verseStart}"
                    } else {
                        "${pinWithContext.bookName} ${pin.chapterNo}:${pin.verseStart}-${pin.verseEnd}"
                    }
                    Text(
                        text = verseRef,
                        style = MaterialTheme.typography.labelMedium,
                        color = hexToColor(pin.color)
                    )
                    val preview = pinWithContext.verses.firstOrNull()?.contents ?: ""
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            currentColorHex = pin.color,
            onColorSelected = { hex ->
                onColorChange(hex)
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }
}
