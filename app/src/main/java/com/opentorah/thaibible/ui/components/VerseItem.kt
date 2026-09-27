package com.opentorah.thaibible.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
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
    pinColorHex: String?,
    isHighlighted: Boolean,
    fontSizeSp: Float,
    onPinToggle: () -> Unit,
    onLongPressBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isHighlighted -> MaterialTheme.colorScheme.tertiaryContainer
            isPinned && pinColorHex != null -> hexToColor(pinColorHex).copy(alpha = 0.15f)
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 500),
        label = "verseBackground"
    )

    // Scale verse number proportionally (60% of body text)
    val verseNumberSize = (fontSizeSp * 0.6f).sp
    val lineHeight = (fontSizeSp * 1.67f).sp  // Thai text needs ~1.67× line height

    val textContent = buildAnnotatedString {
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
    }

    Surface(
        color = backgroundColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SelectionContainer {
                    Text(
                        text = textContent,
                        fontSize = fontSizeSp.sp,
                        lineHeight = lineHeight
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            val resolvedPinColor = if (isPinned && pinColorHex != null) {
                hexToColor(pinColorHex)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .combinedClickable(
                        onClick = onPinToggle,
                        onLongClick = onLongPressBookmark
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPinned) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isPinned) "กดค้างเพื่อเปลี่ยนสี" else "กดค้างเพื่อบุ๊คมาร์คพร้อมเลือกสี",
                    tint = resolvedPinColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
