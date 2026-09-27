package com.opentorah.thaibible.`data`.user.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.opentorah.thaibible.`data`.user.entity.Pin
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class PinDao_Impl(
  __db: RoomDatabase,
) : PinDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPin: EntityInsertAdapter<Pin>

  private val __deleteAdapterOfPin: EntityDeleteOrUpdateAdapter<Pin>
  init {
    this.__db = __db
    this.__insertAdapterOfPin = object : EntityInsertAdapter<Pin>() {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `pins` (`id`,`book_no`,`chapter_no`,`verse_start`,`verse_end`,`note`,`created_at`,`color`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Pin) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.bookNo.toLong())
        statement.bindLong(3, entity.chapterNo.toLong())
        statement.bindLong(4, entity.verseStart.toLong())
        statement.bindLong(5, entity.verseEnd.toLong())
        statement.bindText(6, entity.note)
        statement.bindLong(7, entity.createdAt)
        statement.bindText(8, entity.color)
      }
    }
    this.__deleteAdapterOfPin = object : EntityDeleteOrUpdateAdapter<Pin>() {
      protected override fun createQuery(): String = "DELETE FROM `pins` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Pin) {
        statement.bindLong(1, entity.id)
      }
    }
  }

  public override suspend fun insert(pin: Pin): Long = performSuspending(__db, false, true) {
      _connection ->
    val _result: Long = __insertAdapterOfPin.insertAndReturnId(_connection, pin)
    _result
  }

  public override suspend fun delete(pin: Pin): Unit = performSuspending(__db, false, true) {
      _connection ->
    __deleteAdapterOfPin.handle(_connection, pin)
  }

  public override suspend fun togglePinAtomic(
    bookNo: Int,
    chapterNo: Int,
    verseNo: Int,
  ): Unit = performInTransactionSuspending(__db) {
    super@PinDao_Impl.togglePinAtomic(bookNo, chapterNo, verseNo)
  }

  public override suspend fun pinWithColorAtomic(
    bookNo: Int,
    chapterNo: Int,
    verseNo: Int,
    color: String,
  ): Unit = performInTransactionSuspending(__db) {
    super@PinDao_Impl.pinWithColorAtomic(bookNo, chapterNo, verseNo, color)
  }

  public override fun getAllPins(): Flow<List<Pin>> {
    val _sql: String = "SELECT * FROM pins ORDER BY created_at DESC"
    return createFlow(__db, false, arrayOf("pins")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "book_no")
        val _columnIndexOfChapterNo: Int = getColumnIndexOrThrow(_stmt, "chapter_no")
        val _columnIndexOfVerseStart: Int = getColumnIndexOrThrow(_stmt, "verse_start")
        val _columnIndexOfVerseEnd: Int = getColumnIndexOrThrow(_stmt, "verse_end")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "created_at")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _result: MutableList<Pin> = mutableListOf()
        while (_stmt.step()) {
          val _item: Pin
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpChapterNo: Int
          _tmpChapterNo = _stmt.getLong(_columnIndexOfChapterNo).toInt()
          val _tmpVerseStart: Int
          _tmpVerseStart = _stmt.getLong(_columnIndexOfVerseStart).toInt()
          val _tmpVerseEnd: Int
          _tmpVerseEnd = _stmt.getLong(_columnIndexOfVerseEnd).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          _item =
              Pin(_tmpId,_tmpBookNo,_tmpChapterNo,_tmpVerseStart,_tmpVerseEnd,_tmpNote,_tmpCreatedAt,_tmpColor)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun isVersePinned(
    bookNo: Int,
    chapterNo: Int,
    verseNo: Int,
  ): Flow<Boolean> {
    val _sql: String = """
        |
        |        SELECT EXISTS(
        |            SELECT 1 FROM pins
        |            WHERE book_no = ? AND chapter_no = ?
        |            AND verse_start <= ? AND verse_end >= ?
        |        )
        |    
        """.trimMargin()
    return createFlow(__db, false, arrayOf("pins")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, chapterNo.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, verseNo.toLong())
        _argIndex = 4
        _stmt.bindLong(_argIndex, verseNo.toLong())
        val _result: Boolean
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp != 0
        } else {
          _result = false
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findSingleVersePin(
    bookNo: Int,
    chapterNo: Int,
    verseNo: Int,
  ): Pin? {
    val _sql: String = """
        |
        |        SELECT * FROM pins
        |        WHERE book_no = ? AND chapter_no = ?
        |        AND verse_start = ? AND verse_end = ?
        |        LIMIT 1
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, chapterNo.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, verseNo.toLong())
        _argIndex = 4
        _stmt.bindLong(_argIndex, verseNo.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "book_no")
        val _columnIndexOfChapterNo: Int = getColumnIndexOrThrow(_stmt, "chapter_no")
        val _columnIndexOfVerseStart: Int = getColumnIndexOrThrow(_stmt, "verse_start")
        val _columnIndexOfVerseEnd: Int = getColumnIndexOrThrow(_stmt, "verse_end")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "created_at")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _result: Pin?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpChapterNo: Int
          _tmpChapterNo = _stmt.getLong(_columnIndexOfChapterNo).toInt()
          val _tmpVerseStart: Int
          _tmpVerseStart = _stmt.getLong(_columnIndexOfVerseStart).toInt()
          val _tmpVerseEnd: Int
          _tmpVerseEnd = _stmt.getLong(_columnIndexOfVerseEnd).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          _result =
              Pin(_tmpId,_tmpBookNo,_tmpChapterNo,_tmpVerseStart,_tmpVerseEnd,_tmpNote,_tmpCreatedAt,_tmpColor)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findPinCoveringVerse(
    bookNo: Int,
    chapterNo: Int,
    verseNo: Int,
  ): Pin? {
    val _sql: String = """
        |
        |        SELECT * FROM pins
        |        WHERE book_no = ? AND chapter_no = ?
        |        AND verse_start <= ? AND verse_end >= ?
        |        LIMIT 1
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, chapterNo.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, verseNo.toLong())
        _argIndex = 4
        _stmt.bindLong(_argIndex, verseNo.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "book_no")
        val _columnIndexOfChapterNo: Int = getColumnIndexOrThrow(_stmt, "chapter_no")
        val _columnIndexOfVerseStart: Int = getColumnIndexOrThrow(_stmt, "verse_start")
        val _columnIndexOfVerseEnd: Int = getColumnIndexOrThrow(_stmt, "verse_end")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "created_at")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _result: Pin?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpChapterNo: Int
          _tmpChapterNo = _stmt.getLong(_columnIndexOfChapterNo).toInt()
          val _tmpVerseStart: Int
          _tmpVerseStart = _stmt.getLong(_columnIndexOfVerseStart).toInt()
          val _tmpVerseEnd: Int
          _tmpVerseEnd = _stmt.getLong(_columnIndexOfVerseEnd).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          _result =
              Pin(_tmpId,_tmpBookNo,_tmpChapterNo,_tmpVerseStart,_tmpVerseEnd,_tmpNote,_tmpCreatedAt,_tmpColor)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSingleVersePin(
    bookNo: Int,
    chapterNo: Int,
    verseNo: Int,
  ) {
    val _sql: String = """
        |
        |        DELETE FROM pins
        |        WHERE book_no = ? AND chapter_no = ?
        |        AND verse_start = ? AND verse_end = ?
        |    
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, chapterNo.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, verseNo.toLong())
        _argIndex = 4
        _stmt.bindLong(_argIndex, verseNo.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateColor(pinId: Long, color: String) {
    val _sql: String = "UPDATE pins SET color = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, color)
        _argIndex = 2
        _stmt.bindLong(_argIndex, pinId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
