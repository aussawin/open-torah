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
import com.opentorah.thaibible.data.bible.entity.Chapter;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class ChapterDao_Impl implements ChapterDao {
  private final RoomDatabase __db;

  public ChapterDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
  }

  @Override
  public Flow<List<Chapter>> getChapters(final int bookNo) {
    final String _sql = "SELECT * FROM OPT_CHAPTER WHERE BOOK_NO = ? ORDER BY CHAPTER_NO";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookNo);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"OPT_CHAPTER"}, new Callable<List<Chapter>>() {
      @Override
      @NonNull
      public List<Chapter> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NO");
          final int _cursorIndexOfChapterNo = CursorUtil.getColumnIndexOrThrow(_cursor, "CHAPTER_NO");
          final int _cursorIndexOfVerseCount = CursorUtil.getColumnIndexOrThrow(_cursor, "VERSE_CNT");
          final List<Chapter> _result = new ArrayList<Chapter>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Chapter _item;
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final int _tmpChapterNo;
            _tmpChapterNo = _cursor.getInt(_cursorIndexOfChapterNo);
            final int _tmpVerseCount;
            _tmpVerseCount = _cursor.getInt(_cursorIndexOfVerseCount);
            _item = new Chapter(_tmpBookNo,_tmpChapterNo,_tmpVerseCount);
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
  public Object getChapterCount(final int bookNo, final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT CHAPTER_CNT FROM OPT_BOOK WHERE BOOK_NO = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookNo);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getInt(0);
            }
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
