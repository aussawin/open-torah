package com.opentorah.thaibible.data.user.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.opentorah.thaibible.data.user.entity.Pin
import kotlinx.coroutines.flow.Flow

@Dao
interface PinDao {
    @Query("SELECT * FROM pins ORDER BY created_at DESC")
    fun getAllPins(): Flow<List<Pin>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(pin: Pin): Long

    @Delete
    suspend fun delete(pin: Pin)

    @Query("""
        DELETE FROM pins
        WHERE book_no = :bookNo AND chapter_no = :chapterNo
        AND verse_start = :verseNo AND verse_end = :verseNo
    """)
    suspend fun deleteSingleVersePin(bookNo: Int, chapterNo: Int, verseNo: Int)

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM pins
            WHERE book_no = :bookNo AND chapter_no = :chapterNo
            AND verse_start <= :verseNo AND verse_end >= :verseNo
        )
    """)
    fun isVersePinned(bookNo: Int, chapterNo: Int, verseNo: Int): Flow<Boolean>

    @Query("""
        SELECT * FROM pins
        WHERE book_no = :bookNo AND chapter_no = :chapterNo
        AND verse_start = :verseNo AND verse_end = :verseNo
        LIMIT 1
    """)
    suspend fun findSingleVersePin(bookNo: Int, chapterNo: Int, verseNo: Int): Pin?

    // Atomic find-then-toggle: runs inside a single SQLite transaction so rapid
    // double-taps cannot both see null and both attempt an insert.
    @Transaction
    suspend fun togglePinAtomic(bookNo: Int, chapterNo: Int, verseNo: Int) {
        val existing = findSingleVersePin(bookNo, chapterNo, verseNo)
        if (existing != null) {
            delete(existing)
        } else {
            insert(Pin(bookNo = bookNo, chapterNo = chapterNo, verseStart = verseNo, verseEnd = verseNo))
        }
    }

    @Query("UPDATE pins SET color = :color WHERE id = :pinId")
    suspend fun updateColor(pinId: Long, color: String)

    @Query("""
        SELECT * FROM pins
        WHERE book_no = :bookNo AND chapter_no = :chapterNo
        AND verse_start <= :verseNo AND verse_end >= :verseNo
        LIMIT 1
    """)
    suspend fun findPinCoveringVerse(bookNo: Int, chapterNo: Int, verseNo: Int): Pin?

    // Create pin with color, or update color if pin already exists for this verse.
    @Transaction
    suspend fun pinWithColorAtomic(bookNo: Int, chapterNo: Int, verseNo: Int, color: String) {
        val existing = findSingleVersePin(bookNo, chapterNo, verseNo)
        if (existing != null) {
            updateColor(existing.id, color)
        } else {
            insert(Pin(bookNo = bookNo, chapterNo = chapterNo, verseStart = verseNo, verseEnd = verseNo, color = color))
        }
    }
}
