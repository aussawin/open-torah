package com.opentorah.thaibible.data.bible

import androidx.room.Database
import androidx.room.RoomDatabase
import com.opentorah.thaibible.data.bible.dao.BookDao
import com.opentorah.thaibible.data.bible.dao.ChapterDao
import com.opentorah.thaibible.data.bible.dao.VerseDao
import com.opentorah.thaibible.data.bible.entity.Book
import com.opentorah.thaibible.data.bible.entity.Chapter
import com.opentorah.thaibible.data.bible.entity.Torah
import com.opentorah.thaibible.data.bible.entity.Verse

@Database(
    entities = [Torah::class, Book::class, Chapter::class, Verse::class],
    version = 1,
    exportSchema = true
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao
    abstract fun verseDao(): VerseDao
}
