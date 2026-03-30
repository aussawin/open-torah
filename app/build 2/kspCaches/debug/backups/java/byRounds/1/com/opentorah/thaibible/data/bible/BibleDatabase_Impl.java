package com.opentorah.thaibible.data.bible;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.opentorah.thaibible.data.bible.dao.BookDao;
import com.opentorah.thaibible.data.bible.dao.BookDao_Impl;
import com.opentorah.thaibible.data.bible.dao.ChapterDao;
import com.opentorah.thaibible.data.bible.dao.ChapterDao_Impl;
import com.opentorah.thaibible.data.bible.dao.VerseDao;
import com.opentorah.thaibible.data.bible.dao.VerseDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class BibleDatabase_Impl extends BibleDatabase {
  private volatile BookDao _bookDao;

  private volatile ChapterDao _chapterDao;

  private volatile VerseDao _verseDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `OPT_TORAH` (`TORAH_NM` TEXT NOT NULL, `BOOK_CNT` INTEGER NOT NULL, PRIMARY KEY(`TORAH_NM`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `OPT_BOOK` (`BOOK_NO` INTEGER NOT NULL, `BOOK_TYPE` TEXT NOT NULL, `BOOK_NM` TEXT NOT NULL, `CHAPTER_CNT` INTEGER NOT NULL, PRIMARY KEY(`BOOK_NO`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `OPT_CHAPTER` (`BOOK_NO` INTEGER NOT NULL, `CHAPTER_NO` INTEGER NOT NULL, `VERSE_CNT` INTEGER NOT NULL, PRIMARY KEY(`BOOK_NO`, `CHAPTER_NO`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `OPT_VERSE` (`BOOK_NO` INTEGER NOT NULL, `CHAPTER_NO` INTEGER NOT NULL, `VERSE_NO` INTEGER NOT NULL, `CONTENTS` TEXT NOT NULL, PRIMARY KEY(`BOOK_NO`, `CHAPTER_NO`, `VERSE_NO`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '56e90c3f0f786f2acadf2d5b38c9861d')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `OPT_TORAH`");
        db.execSQL("DROP TABLE IF EXISTS `OPT_BOOK`");
        db.execSQL("DROP TABLE IF EXISTS `OPT_CHAPTER`");
        db.execSQL("DROP TABLE IF EXISTS `OPT_VERSE`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsOPTTORAH = new HashMap<String, TableInfo.Column>(2);
        _columnsOPTTORAH.put("TORAH_NM", new TableInfo.Column("TORAH_NM", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTTORAH.put("BOOK_CNT", new TableInfo.Column("BOOK_CNT", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysOPTTORAH = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesOPTTORAH = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoOPTTORAH = new TableInfo("OPT_TORAH", _columnsOPTTORAH, _foreignKeysOPTTORAH, _indicesOPTTORAH);
        final TableInfo _existingOPTTORAH = TableInfo.read(db, "OPT_TORAH");
        if (!_infoOPTTORAH.equals(_existingOPTTORAH)) {
          return new RoomOpenHelper.ValidationResult(false, "OPT_TORAH(com.opentorah.thaibible.data.bible.entity.Torah).\n"
                  + " Expected:\n" + _infoOPTTORAH + "\n"
                  + " Found:\n" + _existingOPTTORAH);
        }
        final HashMap<String, TableInfo.Column> _columnsOPTBOOK = new HashMap<String, TableInfo.Column>(4);
        _columnsOPTBOOK.put("BOOK_NO", new TableInfo.Column("BOOK_NO", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTBOOK.put("BOOK_TYPE", new TableInfo.Column("BOOK_TYPE", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTBOOK.put("BOOK_NM", new TableInfo.Column("BOOK_NM", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTBOOK.put("CHAPTER_CNT", new TableInfo.Column("CHAPTER_CNT", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysOPTBOOK = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesOPTBOOK = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoOPTBOOK = new TableInfo("OPT_BOOK", _columnsOPTBOOK, _foreignKeysOPTBOOK, _indicesOPTBOOK);
        final TableInfo _existingOPTBOOK = TableInfo.read(db, "OPT_BOOK");
        if (!_infoOPTBOOK.equals(_existingOPTBOOK)) {
          return new RoomOpenHelper.ValidationResult(false, "OPT_BOOK(com.opentorah.thaibible.data.bible.entity.Book).\n"
                  + " Expected:\n" + _infoOPTBOOK + "\n"
                  + " Found:\n" + _existingOPTBOOK);
        }
        final HashMap<String, TableInfo.Column> _columnsOPTCHAPTER = new HashMap<String, TableInfo.Column>(3);
        _columnsOPTCHAPTER.put("BOOK_NO", new TableInfo.Column("BOOK_NO", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTCHAPTER.put("CHAPTER_NO", new TableInfo.Column("CHAPTER_NO", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTCHAPTER.put("VERSE_CNT", new TableInfo.Column("VERSE_CNT", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysOPTCHAPTER = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesOPTCHAPTER = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoOPTCHAPTER = new TableInfo("OPT_CHAPTER", _columnsOPTCHAPTER, _foreignKeysOPTCHAPTER, _indicesOPTCHAPTER);
        final TableInfo _existingOPTCHAPTER = TableInfo.read(db, "OPT_CHAPTER");
        if (!_infoOPTCHAPTER.equals(_existingOPTCHAPTER)) {
          return new RoomOpenHelper.ValidationResult(false, "OPT_CHAPTER(com.opentorah.thaibible.data.bible.entity.Chapter).\n"
                  + " Expected:\n" + _infoOPTCHAPTER + "\n"
                  + " Found:\n" + _existingOPTCHAPTER);
        }
        final HashMap<String, TableInfo.Column> _columnsOPTVERSE = new HashMap<String, TableInfo.Column>(4);
        _columnsOPTVERSE.put("BOOK_NO", new TableInfo.Column("BOOK_NO", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTVERSE.put("CHAPTER_NO", new TableInfo.Column("CHAPTER_NO", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTVERSE.put("VERSE_NO", new TableInfo.Column("VERSE_NO", "INTEGER", true, 3, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOPTVERSE.put("CONTENTS", new TableInfo.Column("CONTENTS", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysOPTVERSE = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesOPTVERSE = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoOPTVERSE = new TableInfo("OPT_VERSE", _columnsOPTVERSE, _foreignKeysOPTVERSE, _indicesOPTVERSE);
        final TableInfo _existingOPTVERSE = TableInfo.read(db, "OPT_VERSE");
        if (!_infoOPTVERSE.equals(_existingOPTVERSE)) {
          return new RoomOpenHelper.ValidationResult(false, "OPT_VERSE(com.opentorah.thaibible.data.bible.entity.Verse).\n"
                  + " Expected:\n" + _infoOPTVERSE + "\n"
                  + " Found:\n" + _existingOPTVERSE);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "56e90c3f0f786f2acadf2d5b38c9861d", "2cb46f83aff4280877b6d48ef7b74447");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "OPT_TORAH","OPT_BOOK","OPT_CHAPTER","OPT_VERSE");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `OPT_TORAH`");
      _db.execSQL("DELETE FROM `OPT_BOOK`");
      _db.execSQL("DELETE FROM `OPT_CHAPTER`");
      _db.execSQL("DELETE FROM `OPT_VERSE`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(BookDao.class, BookDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ChapterDao.class, ChapterDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VerseDao.class, VerseDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public BookDao bookDao() {
    if (_bookDao != null) {
      return _bookDao;
    } else {
      synchronized(this) {
        if(_bookDao == null) {
          _bookDao = new BookDao_Impl(this);
        }
        return _bookDao;
      }
    }
  }

  @Override
  public ChapterDao chapterDao() {
    if (_chapterDao != null) {
      return _chapterDao;
    } else {
      synchronized(this) {
        if(_chapterDao == null) {
          _chapterDao = new ChapterDao_Impl(this);
        }
        return _chapterDao;
      }
    }
  }

  @Override
  public VerseDao verseDao() {
    if (_verseDao != null) {
      return _verseDao;
    } else {
      synchronized(this) {
        if(_verseDao == null) {
          _verseDao = new VerseDao_Impl(this);
        }
        return _verseDao;
      }
    }
  }
}
