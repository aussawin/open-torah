package com.opentorah.thaibible.data.bible.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "OPT_BOOK")
data class Book(
    @PrimaryKey
    @ColumnInfo(name = "BOOK_NO") val bookNo: Int,
    @ColumnInfo(name = "BOOK_TYPE") val bookType: String,   // "O" = Old Testament, "N" = New Testament
    @ColumnInfo(name = "BOOK_NM") val bookName: String,
    @ColumnInfo(name = "CHAPTER_CNT") val chapterCount: Int
)
