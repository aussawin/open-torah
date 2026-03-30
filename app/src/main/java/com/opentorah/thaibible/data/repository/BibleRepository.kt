package com.opentorah.thaibible.data.repository

import com.opentorah.thaibible.data.bible.BibleDatabase
import com.opentorah.thaibible.data.bible.dao.SearchResultTuple
import com.opentorah.thaibible.data.bible.entity.Book
import com.opentorah.thaibible.data.bible.entity.Chapter
import com.opentorah.thaibible.data.bible.entity.Verse
import kotlinx.coroutines.flow.Flow

class BibleRepository(private val bibleDb: BibleDatabase) {
    fun getOldTestamentBooks(): Flow<List<Book>> =
        bibleDb.bookDao().getBooksByType("O")

    fun getNewTestamentBooks(): Flow<List<Book>> =
        bibleDb.bookDao().getBooksByType("N")

    fun getChapters(bookNo: Int): Flow<List<Chapter>> =
        bibleDb.chapterDao().getChapters(bookNo)

    suspend fun getChapterCount(bookNo: Int): Int? =
        bibleDb.chapterDao().getChapterCount(bookNo)

    fun getVerses(bookNo: Int, chapterNo: Int): Flow<List<Verse>> =
        bibleDb.verseDao().getVerses(bookNo, chapterNo)

    suspend fun search(query: String): List<SearchResultTuple> =
        bibleDb.verseDao().search(query)

    suspend fun getBook(bookNo: Int): Book? =
        bibleDb.bookDao().getBook(bookNo)

    suspend fun getVerseRange(bookNo: Int, chapterNo: Int, start: Int, end: Int): List<Verse> =
        bibleDb.verseDao().getVerseRange(bookNo, chapterNo, start, end)
}
