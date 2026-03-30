package com.opentorah.thaibible.data.bible.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "OPT_VERSE",
    primaryKeys = ["BOOK_NO", "CHAPTER_NO", "VERSE_NO"]
)
data class Verse(
    @ColumnInfo(name = "BOOK_NO") val bookNo: Int,
    @ColumnInfo(name = "CHAPTER_NO") val chapterNo: Int,
    @ColumnInfo(name = "VERSE_NO") val verseNo: Int,
    @ColumnInfo(name = "CONTENTS") val contents: String
)
