package com.opentorah.thaibible.data.bible.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "OPT_CHAPTER",
    primaryKeys = ["BOOK_NO", "CHAPTER_NO"]
)
data class Chapter(
    @ColumnInfo(name = "BOOK_NO") val bookNo: Int,
    @ColumnInfo(name = "CHAPTER_NO") val chapterNo: Int,
    @ColumnInfo(name = "VERSE_CNT") val verseCount: Int
)
