package com.opentorah.thaibible.data.user.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pins",
    indices = [Index(
        value = ["book_no", "chapter_no", "verse_start", "verse_end"],
        unique = true
    )]
)
data class Pin(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "book_no") val bookNo: Int,
    @ColumnInfo(name = "chapter_no") val chapterNo: Int,
    @ColumnInfo(name = "verse_start") val verseStart: Int,
    @ColumnInfo(name = "verse_end") val verseEnd: Int,       // == verseStart for single-verse pins
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "color", defaultValue = "#2196F3") val color: String = "#2196F3"
)
