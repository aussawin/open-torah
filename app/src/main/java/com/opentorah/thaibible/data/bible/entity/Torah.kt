package com.opentorah.thaibible.data.bible.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "OPT_TORAH")
data class Torah(
    @PrimaryKey
    @ColumnInfo(name = "TORAH_NM") val torahName: String,
    @ColumnInfo(name = "BOOK_CNT") val bookCount: Int
)
