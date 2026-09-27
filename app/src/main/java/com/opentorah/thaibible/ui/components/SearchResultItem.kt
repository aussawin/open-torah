package com.opentorah.thaibible.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.opentorah.thaibible.data.bible.dao.SearchResultTuple

@Composable
fun SearchResultItem(
    result: SearchResultTuple,
    query: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick, onClickLabel = "เปิดอ่าน ${result.bookName} ${result.chapterNo}:${result.verseNo}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = "${result.bookName} ${result.chapterNo}:${result.verseNo}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            val highlightedText = buildAnnotatedString {
                val text = result.contents
                val cleanQuery = query.replace("\u200B", "")
                var start = 0
                var matchIndex = text.indexOf(cleanQuery, ignoreCase = true)
                while (matchIndex != -1) {
                    append(text.substring(start, matchIndex))
                    pushStyle(SpanStyle(background = MaterialTheme.colorScheme.tertiaryContainer))
                    append(text.substring(matchIndex, matchIndex + cleanQuery.length))
                    pop()
                    start = matchIndex + cleanQuery.length
                    matchIndex = text.indexOf(cleanQuery, start, ignoreCase = true)
                }
                append(text.substring(start))
            }
            Text(
                text = highlightedText,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3
            )
        }
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
    }
}
