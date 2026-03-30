package com.opentorah.thaibible.data.bible.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import com.opentorah.thaibible.data.bible.entity.Book;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class BookDao_Impl implements BookDao {
  private final RoomDatabase __db;

  public BookDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
  }

  @Override
  public Flow<List<Book>> getBooksByType(final String type) {
    final String _sql = "SELECT * FROM OPT_BOOK WHERE BOOK_TYPE = ? ORDER BY BOOK_NO";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, type);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"OPT_BOOK"}, new Callable<List<Book>>() {
      @Override
      @NonNull
      public List<Book> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NO");
          final int _cursorIndexOfBookType = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_TYPE");
          final int _cursorIndexOfBookName = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NM");
          final int _cursorIndexOfChapterCount = CursorUtil.getColumnIndexOrThrow(_cursor, "CHAPTER_CNT");
          final List<Book> _result = new ArrayList<Book>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Book _item;
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final String _tmpBookType;
            _tmpBookType = _cursor.getString(_cursorIndexOfBookType);
            final String _tmpBookName;
            _tmpBookName = _cursor.getString(_cursorIndexOfBookName);
            final int _tmpChapterCount;
            _tmpChapterCount = _cursor.getInt(_cursorIndexOfChapterCount);
            _item = new Book(_tmpBookNo,_tmpBookType,_tmpBookName,_tmpChapterCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Book>> getAllBooks() {
    final String _sql = "SELECT * FROM OPT_BOOK ORDER BY BOOK_NO";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"OPT_BOOK"}, new Callable<List<Book>>() {
      @Override
      @NonNull
      public List<Book> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NO");
          final int _cursorIndexOfBookType = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_TYPE");
          final int _cursorIndexOfBookName = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NM");
          final int _cursorIndexOfChapterCount = CursorUtil.getColumnIndexOrThrow(_cursor, "CHAPTER_CNT");
          final List<Book> _result = new ArrayList<Book>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Book _item;
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final String _tmpBookType;
            _tmpBookType = _cursor.getString(_cursorIndexOfBookType);
            final String _tmpBookName;
            _tmpBookName = _cursor.getString(_cursorIndexOfBookName);
            final int _tmpChapterCount;
            _tmpChapterCount = _cursor.getInt(_cursorIndexOfChapterCount);
            _item = new Book(_tmpBookNo,_tmpBookType,_tmpBookName,_tmpChapterCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getBook(final int bookNo, final Continuation<? super Book> $completion) {
    final String _sql = "SELECT * FROM OPT_BOOK WHERE BOOK_NO = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookNo);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Book>() {
      @Override
      @Nullable
      public Book call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NO");
          final int _cursorIndexOfBookType = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_TYPE");
          final int _cursorIndexOfBookName = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NM");
          final int _cursorIndexOfChapterCount = CursorUtil.getColumnIndexOrThrow(_cursor, "CHAPTER_CNT");
          final Book _result;
          if (_cursor.moveToFirst()) {
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final String _tmpBookType;
            _tmpBookType = _cursor.getString(_cursorIndexOfBookType);
            final String _tmpBookName;
            _tmpBookName = _cursor.getString(_cursorIndexOfBookName);
            final int _tmpChapterCount;
            _tmpChapterCount = _cursor.getInt(_cursorIndexOfChapterCount);
            _result = new Book(_tmpBookNo,_tmpBookType,_tmpBookName,_tmpChapterCount);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
