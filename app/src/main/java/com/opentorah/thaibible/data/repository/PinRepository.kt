package com.opentorah.thaibible.data.repository

import com.opentorah.thaibible.data.bible.entity.Verse
import com.opentorah.thaibible.data.user.dao.PinDao
import com.opentorah.thaibible.data.user.entity.Pin
import kotlinx.coroutines.flow.Flow

class PinRepository(
    private val pinDao: PinDao,
    private val bibleRepository: BibleRepository
) {
    fun getAllPins(): Flow<List<Pin>> = pinDao.getAllPins()

    suspend fun togglePin(bookNo: Int, chapterNo: Int, verseNo: Int) {
        pinDao.togglePinAtomic(bookNo, chapterNo, verseNo)
    }

    suspend fun pinRange(bookNo: Int, chapterNo: Int, verseStart: Int, verseEnd: Int) {
        pinDao.insert(Pin(bookNo = bookNo, chapterNo = chapterNo, verseStart = verseStart, verseEnd = verseEnd))
    }

    suspend fun removePin(pin: Pin) = pinDao.delete(pin)

    suspend fun updatePinColor(pinId: Long, color: String) = pinDao.updateColor(pinId, color)

    suspend fun pinWithColor(bookNo: Int, chapterNo: Int, verseNo: Int, color: String) =
        pinDao.pinWithColorAtomic(bookNo, chapterNo, verseNo, color)

    suspend fun findPinCoveringVerse(bookNo: Int, chapterNo: Int, verseNo: Int): Pin? =
        pinDao.findPinCoveringVerse(bookNo, chapterNo, verseNo)

    fun isVersePinned(bookNo: Int, chapterNo: Int, verseNo: Int): Flow<Boolean> =
        pinDao.isVersePinned(bookNo, chapterNo, verseNo)

    // Accepts the already-collected pin list to avoid a race condition where a second
    // getAllPins().first() call could return different data than what triggered collection.
    suspend fun getPinsWithContext(pins: List<Pin>): List<PinWithContext> {
        return pins.mapNotNull { pin ->
            val book = bibleRepository.getBook(pin.bookNo) ?: return@mapNotNull null
            val verses = bibleRepository.getVerseRange(pin.bookNo, pin.chapterNo, pin.verseStart, pin.verseEnd)
            PinWithContext(pin = pin, bookName = book.bookName, verses = verses)
        }
    }
}

data class PinWithContext(
    val pin: Pin,
    val bookName: String,
    val verses: List<Verse>
)
