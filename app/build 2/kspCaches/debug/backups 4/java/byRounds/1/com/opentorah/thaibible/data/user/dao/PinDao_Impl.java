package com.opentorah.thaibible.data.user.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.opentorah.thaibible.data.user.entity.Pin;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PinDao_Impl implements PinDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Pin> __insertionAdapterOfPin;

  private final EntityDeletionOrUpdateAdapter<Pin> __deletionAdapterOfPin;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSingleVersePin;

  public PinDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPin = new EntityInsertionAdapter<Pin>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `pins` (`id`,`book_no`,`chapter_no`,`verse_start`,`verse_end`,`note`,`created_at`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Pin entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getBookNo());
        statement.bindLong(3, entity.getChapterNo());
        statement.bindLong(4, entity.getVerseStart());
        statement.bindLong(5, entity.getVerseEnd());
        statement.bindString(6, entity.getNote());
        statement.bindLong(7, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfPin = new EntityDeletionOrUpdateAdapter<Pin>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `pins` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Pin entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteSingleVersePin = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        DELETE FROM pins\n"
                + "        WHERE book_no = ? AND chapter_no = ?\n"
                + "        AND verse_start = ? AND verse_end = ?\n"
                + "    ";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Pin pin, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPin.insertAndReturnId(pin);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Pin pin, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPin.handle(pin);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object togglePinAtomic(final int bookNo, final int chapterNo, final int verseNo,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> PinDao.DefaultImpls.togglePinAtomic(PinDao_Impl.this, bookNo, chapterNo, verseNo, __cont), $completion);
  }

  @Override
  public Object deleteSingleVersePin(final int bookNo, final int chapterNo, final int verseNo,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSingleVersePin.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, bookNo);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, chapterNo);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, verseNo);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, verseNo);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteSingleVersePin.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Pin>> getAllPins() {
    final String _sql = "SELECT * FROM pins ORDER BY created_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"pins"}, new Callable<List<Pin>>() {
      @Override
      @NonNull
      public List<Pin> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "book_no");
          final int _cursorIndexOfChapterNo = CursorUtil.getColumnIndexOrThrow(_cursor, "chapter_no");
          final int _cursorIndexOfVerseStart = CursorUtil.getColumnIndexOrThrow(_cursor, "verse_start");
          final int _cursorIndexOfVerseEnd = CursorUtil.getColumnIndexOrThrow(_cursor, "verse_end");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<Pin> _result = new ArrayList<Pin>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Pin _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final int _tmpChapterNo;
            _tmpChapterNo = _cursor.getInt(_cursorIndexOfChapterNo);
            final int _tmpVerseStart;
            _tmpVerseStart = _cursor.getInt(_cursorIndexOfVerseStart);
            final int _tmpVerseEnd;
            _tmpVerseEnd = _cursor.getInt(_cursorIndexOfVerseEnd);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Pin(_tmpId,_tmpBookNo,_tmpChapterNo,_tmpVerseStart,_tmpVerseEnd,_tmpNote,_tmpCreatedAt);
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
  public Flow<Boolean> isVersePinned(final int bookNo, final int chapterNo, final int verseNo) {
    final String _sql = "\n"
            + "        SELECT EXISTS(\n"
            + "            SELECT 1 FROM pins\n"
            + "            WHERE book_no = ? AND chapter_no = ?\n"
            + "            AND verse_start <= ? AND verse_end >= ?\n"
            + "        )\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 4);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookNo);
    _argIndex = 2;
    _statement.bindLong(_argIndex, chapterNo);
    _argIndex = 3;
    _statement.bindLong(_argIndex, verseNo);
    _argIndex = 4;
    _statement.bindLong(_argIndex, verseNo);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"pins"}, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp != 0;
          } else {
            _result = false;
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
  public Object findSingleVersePin(final int bookNo, final int chapterNo, final int verseNo,
      final Continuation<? super Pin> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM pins\n"
            + "        WHERE book_no = ? AND chapter_no = ?\n"
            + "        AND verse_start = ? AND verse_end = ?\n"
            + "        LIMIT 1\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 4);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookNo);
    _argIndex = 2;
    _statement.bindLong(_argIndex, chapterNo);
    _argIndex = 3;
    _statement.bindLong(_argIndex, verseNo);
    _argIndex = 4;
    _statement.bindLong(_argIndex, verseNo);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Pin>() {
      @Override
      @Nullable
      public Pin call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBookNo = CursorUtil.getColumnIndexOrThrow(_cursor, "book_no");
          final int _cursorIndexOfChapterNo = CursorUtil.getColumnIndexOrThrow(_cursor, "chapter_no");
          final int _cursorIndexOfVerseStart = CursorUtil.getColumnIndexOrThrow(_cursor, "verse_start");
          final int _cursorIndexOfVerseEnd = CursorUtil.getColumnIndexOrThrow(_cursor, "verse_end");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final Pin _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpBookNo;
            _tmpBookNo = _cursor.getInt(_cursorIndexOfBookNo);
            final int _tmpChapterNo;
            _tmpChapterNo = _cursor.getInt(_cursorIndexOfChapterNo);
            final int _tmpVerseStart;
            _tmpVerseStart = _cursor.getInt(_cursorIndexOfVerseStart);
            final int _tmpVerseEnd;
            _tmpVerseEnd = _cursor.getInt(_cursorIndexOfVerseEnd);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Pin(_tmpId,_tmpBookNo,_tmpChapterNo,_tmpVerseStart,_tmpVerseEnd,_tmpNote,_tmpCreatedAt);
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
