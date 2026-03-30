package com.opentorah.thaibible.data.bible.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Query
import com.opentorah.thaibible.data.bible.entity.Verse
import kotlinx.coroutines.flow.Flow

@Dao
interface VerseDao {
    @Query("""
        SELECT * FROM OPT_VERSE
        WHERE BOOK_NO = :bookNo AND CHAPTER_NO = :chapterNo
        ORDER BY VERSE_NO
    """)
    fun getVerses(bookNo: Int, chapterNo: Int): Flow<List<Verse>>

    // LIKE search across all verses (sufficient for 31K rows).
    // Caller must strip U+200B and escape LIKE metacharacters before calling.
    @Query("""
        SELECT v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO, v.CONTENTS,
               b.BOOK_NM AS bookName
        FROM OPT_VERSE v
        JOIN OPT_BOOK b ON v.BOOK_NO = b.BOOK_NO
        WHERE v.CONTENTS LIKE '%' || :query || '%' ESCAPE '\'
        ORDER BY v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO
        LIMIT 200
    """)
    suspend fun search(query: String): List<SearchResultTuple>

    @Query("""
        SELECT * FROM OPT_VERSE
        WHERE BOOK_NO = :bookNo AND CHAPTER_NO = :chapterNo
        AND VERSE_NO BETWEEN :verseStart AND :verseEnd
        ORDER BY VERSE_NO
    """)
    suspend fun getVerseRange(bookNo: Int, chapterNo: Int, verseStart: Int, verseEnd: Int): List<Verse>
}

data class SearchResultTuple(
    @ColumnInfo(name = "BOOK_NO") val bookNo: Int,
    @ColumnInfo(name = "CHAPTER_NO") val chapterNo: Int,
    @ColumnInfo(name = "VERSE_NO") val verseNo: Int,
    @ColumnInfo(name = "CONTENTS") val contents: String,
    @ColumnInfo(name = "bookName") val bookName: String
)
