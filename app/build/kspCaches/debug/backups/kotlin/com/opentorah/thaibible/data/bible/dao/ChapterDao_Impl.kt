package com.opentorah.thaibible.`data`.bible.dao

import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.opentorah.thaibible.`data`.bible.entity.Chapter
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ChapterDao_Impl(
  __db: RoomDatabase,
) : ChapterDao {
  private val __db: RoomDatabase
  init {
    this.__db = __db
  }

  public override fun getChapters(bookNo: Int): Flow<List<Chapter>> {
    val _sql: String = "SELECT * FROM OPT_CHAPTER WHERE BOOK_NO = ? ORDER BY CHAPTER_NO"
    return createFlow(__db, false, arrayOf("OPT_CHAPTER")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "BOOK_NO")
        val _columnIndexOfChapterNo: Int = getColumnIndexOrThrow(_stmt, "CHAPTER_NO")
        val _columnIndexOfVerseCount: Int = getColumnIndexOrThrow(_stmt, "VERSE_CNT")
        val _result: MutableList<Chapter> = mutableListOf()
        while (_stmt.step()) {
          val _item: Chapter
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpChapterNo: Int
          _tmpChapterNo = _stmt.getLong(_columnIndexOfChapterNo).toInt()
          val _tmpVerseCount: Int
          _tmpVerseCount = _stmt.getLong(_columnIndexOfVerseCount).toInt()
          _item = Chapter(_tmpBookNo,_tmpChapterNo,_tmpVerseCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getChapterCount(bookNo: Int): Int? {
    val _sql: String = "SELECT CHAPTER_CNT FROM OPT_BOOK WHERE BOOK_NO = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        val _result: Int?
        if (_stmt.step()) {
          if (_stmt.isNull(0)) {
            _result = null
          } else {
            _result = _stmt.getLong(0).toInt()
          }
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
