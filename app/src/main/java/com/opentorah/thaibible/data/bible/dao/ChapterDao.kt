package com.opentorah.thaibible.data.bible.dao

import androidx.room.Dao
import androidx.room.Query
import com.opentorah.thaibible.data.bible.entity.Chapter
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Query("SELECT * FROM OPT_CHAPTER WHERE BOOK_NO = :bookNo ORDER BY CHAPTER_NO")
    fun getChapters(bookNo: Int): Flow<List<Chapter>>

    @Query("SELECT CHAPTER_CNT FROM OPT_BOOK WHERE BOOK_NO = :bookNo")
    suspend fun getChapterCount(bookNo: Int): Int?
}
