package com.opentorah.thaibible.`data`.bible.dao

import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.opentorah.thaibible.`data`.bible.entity.Book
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
public class BookDao_Impl(
  __db: RoomDatabase,
) : BookDao {
  private val __db: RoomDatabase
  init {
    this.__db = __db
  }

  public override fun getBooksByType(type: String): Flow<List<Book>> {
    val _sql: String = "SELECT * FROM OPT_BOOK WHERE BOOK_TYPE = ? ORDER BY BOOK_NO"
    return createFlow(__db, false, arrayOf("OPT_BOOK")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, type)
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "BOOK_NO")
        val _columnIndexOfBookType: Int = getColumnIndexOrThrow(_stmt, "BOOK_TYPE")
        val _columnIndexOfBookName: Int = getColumnIndexOrThrow(_stmt, "BOOK_NM")
        val _columnIndexOfChapterCount: Int = getColumnIndexOrThrow(_stmt, "CHAPTER_CNT")
        val _result: MutableList<Book> = mutableListOf()
        while (_stmt.step()) {
          val _item: Book
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpBookType: String
          _tmpBookType = _stmt.getText(_columnIndexOfBookType)
          val _tmpBookName: String
          _tmpBookName = _stmt.getText(_columnIndexOfBookName)
          val _tmpChapterCount: Int
          _tmpChapterCount = _stmt.getLong(_columnIndexOfChapterCount).toInt()
          _item = Book(_tmpBookNo,_tmpBookType,_tmpBookName,_tmpChapterCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllBooks(): Flow<List<Book>> {
    val _sql: String = "SELECT * FROM OPT_BOOK ORDER BY BOOK_NO"
    return createFlow(__db, false, arrayOf("OPT_BOOK")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "BOOK_NO")
        val _columnIndexOfBookType: Int = getColumnIndexOrThrow(_stmt, "BOOK_TYPE")
        val _columnIndexOfBookName: Int = getColumnIndexOrThrow(_stmt, "BOOK_NM")
        val _columnIndexOfChapterCount: Int = getColumnIndexOrThrow(_stmt, "CHAPTER_CNT")
        val _result: MutableList<Book> = mutableListOf()
        while (_stmt.step()) {
          val _item: Book
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpBookType: String
          _tmpBookType = _stmt.getText(_columnIndexOfBookType)
          val _tmpBookName: String
          _tmpBookName = _stmt.getText(_columnIndexOfBookName)
          val _tmpChapterCount: Int
          _tmpChapterCount = _stmt.getLong(_columnIndexOfChapterCount).toInt()
          _item = Book(_tmpBookNo,_tmpBookType,_tmpBookName,_tmpChapterCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getBook(bookNo: Int): Book? {
    val _sql: String = "SELECT * FROM OPT_BOOK WHERE BOOK_NO = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "BOOK_NO")
        val _columnIndexOfBookType: Int = getColumnIndexOrThrow(_stmt, "BOOK_TYPE")
        val _columnIndexOfBookName: Int = getColumnIndexOrThrow(_stmt, "BOOK_NM")
        val _columnIndexOfChapterCount: Int = getColumnIndexOrThrow(_stmt, "CHAPTER_CNT")
        val _result: Book?
        if (_stmt.step()) {
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpBookType: String
          _tmpBookType = _stmt.getText(_columnIndexOfBookType)
          val _tmpBookName: String
          _tmpBookName = _stmt.getText(_columnIndexOfBookName)
          val _tmpChapterCount: Int
          _tmpChapterCount = _stmt.getLong(_columnIndexOfChapterCount).toInt()
          _result = Book(_tmpBookNo,_tmpBookType,_tmpBookName,_tmpChapterCount)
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
