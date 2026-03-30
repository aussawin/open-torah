package com.opentorah.thaibible.`data`.bible.dao

import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.opentorah.thaibible.`data`.bible.entity.Verse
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
public class VerseDao_Impl(
  __db: RoomDatabase,
) : VerseDao {
  private val __db: RoomDatabase
  init {
    this.__db = __db
  }

  public override fun getVerses(bookNo: Int, chapterNo: Int): Flow<List<Verse>> {
    val _sql: String = """
        |
        |        SELECT * FROM OPT_VERSE
        |        WHERE BOOK_NO = ? AND CHAPTER_NO = ?
        |        ORDER BY VERSE_NO
        |    
        """.trimMargin()
    return createFlow(__db, false, arrayOf("OPT_VERSE")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, bookNo.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, chapterNo.toLong())
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "BOOK_NO")
        val _columnIndexOfChapterNo: Int = getColumnIndexOrThrow(_stmt, "CHAPTER_NO")
        val _columnIndexOfVerseNo: Int = getColumnIndexOrThrow(_stmt, "VERSE_NO")
        val _columnIndexOfContents: Int = getColumnIndexOrThrow(_stmt, "CONTENTS")
        val _result: MutableList<Verse> = mutableListOf()
        while (_stmt.step()) {
          val _item: Verse
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpChapterNo: Int
          _tmpChapterNo = _stmt.getLong(_columnIndexOfChapterNo).toInt()
          val _tmpVerseNo: Int
          _tmpVerseNo = _stmt.getLong(_columnIndexOfVerseNo).toInt()
          val _tmpContents: String
          _tmpContents = _stmt.getText(_columnIndexOfContents)
          _item = Verse(_tmpBookNo,_tmpChapterNo,_tmpVerseNo,_tmpContents)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun search(query: String): List<SearchResultTuple> {
    val _sql: String = """
        |
        |        SELECT v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO, v.CONTENTS,
        |               b.BOOK_NM AS bookName
        |        FROM OPT_VERSE v
        |        JOIN OPT_BOOK b ON v.BOOK_NO = b.BOOK_NO
        |        WHERE v.CONTENTS LIKE '%' || ? || '%' ESCAPE '\'
        |        ORDER BY v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO
        |        LIMIT 200
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, query)
        val _columnIndexOfBookNo: Int = 0
        val _columnIndexOfChapterNo: Int = 1
        val _columnIndexOfVerseNo: Int = 2
        val _columnIndexOfContents: Int = 3
        val _columnIndexOfBookName: Int = 4
        val _result: MutableList<SearchResultTuple> = mutableListOf()
        while (_stmt.step()) {
          val _item: SearchResultTuple
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpChapterNo: Int
          _tmpChapterNo = _stmt.getLong(_columnIndexOfChapterNo).toInt()
          val _tmpVerseNo: Int
          _tmpVerseNo = _stmt.getLong(_columnIndexOfVerseNo).toInt()
          val _tmpContents: String
          _tmpContents = _stmt.getText(_columnIndexOfContents)
          val _tmpBookName: String
          _tmpBookName = _stmt.getText(_columnIndexOfBookName)
          _item = SearchResultTuple(_tmpBookNo,_tmpChapterNo,_tmpVerseNo,_tmpContents,_tmpBookName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getVerseRange(
    bookNo: Int,
    chapterNo: Int,
    verseStart: Int,
    verseEnd: Int,
  ): List<Verse> {
    val _sql: String = """
        |
        |        SELECT * FROM OPT_VERSE
        |        WHERE BOOK_NO = ? AND CHAPTER_NO = ?
        |        AND VERSE_NO BETWEEN ? AND ?
        |        ORDER BY VERSE_NO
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
        _stmt.bindLong(_argIndex, verseStart.toLong())
        _argIndex = 4
        _stmt.bindLong(_argIndex, verseEnd.toLong())
        val _columnIndexOfBookNo: Int = getColumnIndexOrThrow(_stmt, "BOOK_NO")
        val _columnIndexOfChapterNo: Int = getColumnIndexOrThrow(_stmt, "CHAPTER_NO")
        val _columnIndexOfVerseNo: Int = getColumnIndexOrThrow(_stmt, "VERSE_NO")
        val _columnIndexOfContents: Int = getColumnIndexOrThrow(_stmt, "CONTENTS")
        val _result: MutableList<Verse> = mutableListOf()
        while (_stmt.step()) {
          val _item: Verse
          val _tmpBookNo: Int
          _tmpBookNo = _stmt.getLong(_columnIndexOfBookNo).toInt()
          val _tmpChapterNo: Int
          _tmpChapterNo = _stmt.getLong(_columnIndexOfChapterNo).toInt()
          val _tmpVerseNo: Int
          _tmpVerseNo = _stmt.getLong(_columnIndexOfVerseNo).toInt()
          val _tmpContents: String
          _tmpContents = _stmt.getText(_columnIndexOfContents)
          _item = Verse(_tmpBookNo,_tmpChapterNo,_tmpVerseNo,_tmpContents)
          _result.add(_item)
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
