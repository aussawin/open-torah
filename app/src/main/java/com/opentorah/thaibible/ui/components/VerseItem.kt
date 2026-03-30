package com.opentorah.thaibible.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opentorah.thaibible.data.bible.entity.Verse

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VerseItem(
    verse: Verse,
    isPinned: Boolean,
    isHighlighted: Boolean,
    isSelected: Boolean,
    inSelectionMode: Boolean,
    fontSizeSp: Float,
    onPinToggle: () -> Unit,
    onLongPress: () -> Unit,
    onTapInSelectionMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isHighlighted -> MaterialTheme.colorScheme.tertiaryContainer
            isSelected -> MaterialTheme.colorScheme.secondaryContainer
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 500),
        label = "verseBackground"
    )

    // Scale verse number proportionally (60% of body text)
    val verseNumberSize = (fontSizeSp * 0.6f).sp
    val lineHeight = (fontSizeSp * 1.67f).sp  // Thai text needs ~1.67× line height

    Surface(
        color = backgroundColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .combinedClickable(
                    onClick = { if (inSelectionMode) onTapInSelectionMode() },
                    onLongClick = onLongPress
                )
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = buildAnnotatedString {
                    // Superscript verse number
                    pushStyle(
                        SpanStyle(
                            fontSize = verseNumberSize,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            baselineShift = androidx.compose.ui.text.style.BaselineShift.Superscript
                        )
                    )
                    append("${verse.verseNo} ")
                    pop()
                    append(verse.contents)
                },
                fontSize = fontSizeSp.sp,
                lineHeight = lineHeight,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            if (!inSelectionMode) {
                IconButton(onClick = onPinToggle) {
                    Icon(
                        imageVector = if (isPinned) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isPinned) "ยกเลิกบุ๊คมาร์ค" else "บุ๊คมาร์ค",
                        tint = if (isPinned) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
