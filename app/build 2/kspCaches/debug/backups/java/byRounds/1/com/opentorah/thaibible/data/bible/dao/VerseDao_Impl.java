package com.opentorah.thaibible.data.bible.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import com.opentorah.thaibible.data.bible.entity.Verse;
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
public final class VerseDao_Impl implements VerseDao {
  private final RoomDatabase __db;

  public VerseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
  }

  @Override
  public Flow<List<Verse>> getVerses(final int bookNo, final int chapterNo) {
    final String _sql = "\n"
            + "        SELECT * FROM OPT_VERSE\n"
            + "        WHERE BOOK_NO = ? AND CHAPTER_NO = ?\n"
            + "        ORDER BY VERSE_NO\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookNo);
    _argIndex = 2;
    _statement.bindLong(_argIndex, chapterNo);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"OPT_VERSE"}, new Callable<List<Verse>>() {
      @Override
      @NonNull
      public List<Verse> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NO");
          final int _cursorIndexOfChapterNo = CursorUtil.getColumnIndexOrThrow(_cursor, "CHAPTER_NO");
          final int _cursorIndexOfVerseNo = CursorUtil.getColumnIndexOrThrow(_cursor, "VERSE_NO");
          final int _cursorIndexOfContents = CursorUtil.getColumnIndexOrThrow(_cursor, "CONTENTS");
          final List<Verse> _result = new ArrayList<Verse>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Verse _item;
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final int _tmpChapterNo;
            _tmpChapterNo = _cursor.getInt(_cursorIndexOfChapterNo);
            final int _tmpVerseNo;
            _tmpVerseNo = _cursor.getInt(_cursorIndexOfVerseNo);
            final String _tmpContents;
            _tmpContents = _cursor.getString(_cursorIndexOfContents);
            _item = new Verse(_tmpBookNo,_tmpChapterNo,_tmpVerseNo,_tmpContents);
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
  public Object search(final String query,
      final Continuation<? super List<SearchResultTuple>> $completion) {
    final String _sql = "\n"
            + "        SELECT v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO, v.CONTENTS,\n"
            + "               b.BOOK_NM AS bookName\n"
            + "        FROM OPT_VERSE v\n"
            + "        JOIN OPT_BOOK b ON v.BOOK_NO = b.BOOK_NO\n"
            + "        WHERE v.CONTENTS LIKE '%' || ? || '%' ESCAPE '\\'\n"
            + "        ORDER BY v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO\n"
            + "        LIMIT 200\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SearchResultTuple>>() {
      @Override
      @NonNull
      public List<SearchResultTuple> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBookNo = 0;
          final int _cursorIndexOfChapterNo = 1;
          final int _cursorIndexOfVerseNo = 2;
          final int _cursorIndexOfContents = 3;
          final int _cursorIndexOfBookName = 4;
          final List<SearchResultTuple> _result = new ArrayList<SearchResultTuple>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SearchResultTuple _item;
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final int _tmpChapterNo;
            _tmpChapterNo = _cursor.getInt(_cursorIndexOfChapterNo);
            final int _tmpVerseNo;
            _tmpVerseNo = _cursor.getInt(_cursorIndexOfVerseNo);
            final String _tmpContents;
            _tmpContents = _cursor.getString(_cursorIndexOfContents);
            final String _tmpBookName;
            _tmpBookName = _cursor.getString(_cursorIndexOfBookName);
            _item = new SearchResultTuple(_tmpBookNo,_tmpChapterNo,_tmpVerseNo,_tmpContents,_tmpBookName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getVerseRange(final int bookNo, final int chapterNo, final int verseStart,
      final int verseEnd, final Continuation<? super List<Verse>> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM OPT_VERSE\n"
            + "        WHERE BOOK_NO = ? AND CHAPTER_NO = ?\n"
            + "        AND VERSE_NO BETWEEN ? AND ?\n"
            + "        ORDER BY VERSE_NO\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 4);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookNo);
    _argIndex = 2;
    _statement.bindLong(_argIndex, chapterNo);
    _argIndex = 3;
    _statement.bindLong(_argIndex, verseStart);
    _argIndex = 4;
    _statement.bindLong(_argIndex, verseEnd);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Verse>>() {
      @Override
      @NonNull
      public List<Verse> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "BOOK_NO");
          final int _cursorIndexOfChapterNo = CursorUtil.getColumnIndexOrThrow(_cursor, "CHAPTER_NO");
          final int _cursorIndexOfVerseNo = CursorUtil.getColumnIndexOrThrow(_cursor, "VERSE_NO");
          final int _cursorIndexOfContents = CursorUtil.getColumnIndexOrThrow(_cursor, "CONTENTS");
          final List<Verse> _result = new ArrayList<Verse>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Verse _item;
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final int _tmpChapterNo;
            _tmpChapterNo = _cursor.getInt(_cursorIndexOfChapterNo);
            final int _tmpVerseNo;
            _tmpVerseNo = _cursor.getInt(_cursorIndexOfVerseNo);
            final String _tmpContents;
            _tmpContents = _cursor.getString(_cursorIndexOfContents);
            _item = new Verse(_tmpBookNo,_tmpChapterNo,_tmpVerseNo,_tmpContents);
            _result.add(_item);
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
