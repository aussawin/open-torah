package com.opentorah.thaibible.`data`.bible

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.opentorah.thaibible.`data`.bible.dao.BookDao
import com.opentorah.thaibible.`data`.bible.dao.BookDao_Impl
import com.opentorah.thaibible.`data`.bible.dao.ChapterDao
import com.opentorah.thaibible.`data`.bible.dao.ChapterDao_Impl
import com.opentorah.thaibible.`data`.bible.dao.VerseDao
import com.opentorah.thaibible.`data`.bible.dao.VerseDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BibleDatabase_Impl : BibleDatabase() {
  private val _bookDao: Lazy<BookDao> = lazy {
    BookDao_Impl(this)
  }

  private val _chapterDao: Lazy<ChapterDao> = lazy {
    ChapterDao_Impl(this)
  }

  private val _verseDao: Lazy<VerseDao> = lazy {
    VerseDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "56e90c3f0f786f2acadf2d5b38c9861d", "2cb46f83aff4280877b6d48ef7b74447") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `OPT_TORAH` (`TORAH_NM` TEXT NOT NULL, `BOOK_CNT` INTEGER NOT NULL, PRIMARY KEY(`TORAH_NM`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `OPT_BOOK` (`BOOK_NO` INTEGER NOT NULL, `BOOK_TYPE` TEXT NOT NULL, `BOOK_NM` TEXT NOT NULL, `CHAPTER_CNT` INTEGER NOT NULL, PRIMARY KEY(`BOOK_NO`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `OPT_CHAPTER` (`BOOK_NO` INTEGER NOT NULL, `CHAPTER_NO` INTEGER NOT NULL, `VERSE_CNT` INTEGER NOT NULL, PRIMARY KEY(`BOOK_NO`, `CHAPTER_NO`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `OPT_VERSE` (`BOOK_NO` INTEGER NOT NULL, `CHAPTER_NO` INTEGER NOT NULL, `VERSE_NO` INTEGER NOT NULL, `CONTENTS` TEXT NOT NULL, PRIMARY KEY(`BOOK_NO`, `CHAPTER_NO`, `VERSE_NO`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '56e90c3f0f786f2acadf2d5b38c9861d')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `OPT_TORAH`")
        connection.execSQL("DROP TABLE IF EXISTS `OPT_BOOK`")
        connection.execSQL("DROP TABLE IF EXISTS `OPT_CHAPTER`")
        connection.execSQL("DROP TABLE IF EXISTS `OPT_VERSE`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsOPTTORAH: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOPTTORAH.put("TORAH_NM", TableInfo.Column("TORAH_NM", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTTORAH.put("BOOK_CNT", TableInfo.Column("BOOK_CNT", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOPTTORAH: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesOPTTORAH: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoOPTTORAH: TableInfo = TableInfo("OPT_TORAH", _columnsOPTTORAH,
            _foreignKeysOPTTORAH, _indicesOPTTORAH)
        val _existingOPTTORAH: TableInfo = read(connection, "OPT_TORAH")
        if (!_infoOPTTORAH.equals(_existingOPTTORAH)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |OPT_TORAH(com.opentorah.thaibible.data.bible.entity.Torah).
              | Expected:
              |""".trimMargin() + _infoOPTTORAH + """
              |
              | Found:
              |""".trimMargin() + _existingOPTTORAH)
        }
        val _columnsOPTBOOK: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOPTBOOK.put("BOOK_NO", TableInfo.Column("BOOK_NO", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTBOOK.put("BOOK_TYPE", TableInfo.Column("BOOK_TYPE", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTBOOK.put("BOOK_NM", TableInfo.Column("BOOK_NM", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTBOOK.put("CHAPTER_CNT", TableInfo.Column("CHAPTER_CNT", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOPTBOOK: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesOPTBOOK: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoOPTBOOK: TableInfo = TableInfo("OPT_BOOK", _columnsOPTBOOK, _foreignKeysOPTBOOK,
            _indicesOPTBOOK)
        val _existingOPTBOOK: TableInfo = read(connection, "OPT_BOOK")
        if (!_infoOPTBOOK.equals(_existingOPTBOOK)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |OPT_BOOK(com.opentorah.thaibible.data.bible.entity.Book).
              | Expected:
              |""".trimMargin() + _infoOPTBOOK + """
              |
              | Found:
              |""".trimMargin() + _existingOPTBOOK)
        }
        val _columnsOPTCHAPTER: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOPTCHAPTER.put("BOOK_NO", TableInfo.Column("BOOK_NO", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTCHAPTER.put("CHAPTER_NO", TableInfo.Column("CHAPTER_NO", "INTEGER", true, 2,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTCHAPTER.put("VERSE_CNT", TableInfo.Column("VERSE_CNT", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOPTCHAPTER: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesOPTCHAPTER: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoOPTCHAPTER: TableInfo = TableInfo("OPT_CHAPTER", _columnsOPTCHAPTER,
            _foreignKeysOPTCHAPTER, _indicesOPTCHAPTER)
        val _existingOPTCHAPTER: TableInfo = read(connection, "OPT_CHAPTER")
        if (!_infoOPTCHAPTER.equals(_existingOPTCHAPTER)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |OPT_CHAPTER(com.opentorah.thaibible.data.bible.entity.Chapter).
              | Expected:
              |""".trimMargin() + _infoOPTCHAPTER + """
              |
              | Found:
              |""".trimMargin() + _existingOPTCHAPTER)
        }
        val _columnsOPTVERSE: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOPTVERSE.put("BOOK_NO", TableInfo.Column("BOOK_NO", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTVERSE.put("CHAPTER_NO", TableInfo.Column("CHAPTER_NO", "INTEGER", true, 2, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTVERSE.put("VERSE_NO", TableInfo.Column("VERSE_NO", "INTEGER", true, 3, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOPTVERSE.put("CONTENTS", TableInfo.Column("CONTENTS", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOPTVERSE: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesOPTVERSE: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoOPTVERSE: TableInfo = TableInfo("OPT_VERSE", _columnsOPTVERSE,
            _foreignKeysOPTVERSE, _indicesOPTVERSE)
        val _existingOPTVERSE: TableInfo = read(connection, "OPT_VERSE")
        if (!_infoOPTVERSE.equals(_existingOPTVERSE)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |OPT_VERSE(com.opentorah.thaibible.data.bible.entity.Verse).
              | Expected:
              |""".trimMargin() + _infoOPTVERSE + """
              |
              | Found:
              |""".trimMargin() + _existingOPTVERSE)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "OPT_TORAH", "OPT_BOOK",
        "OPT_CHAPTER", "OPT_VERSE")
  }

  public override fun clearAllTables() {
    super.performClear(false, "OPT_TORAH", "OPT_BOOK", "OPT_CHAPTER", "OPT_VERSE")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(BookDao::class, BookDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ChapterDao::class, ChapterDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(VerseDao::class, VerseDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun bookDao(): BookDao = _bookDao.value

  public override fun chapterDao(): ChapterDao = _chapterDao.value

  public override fun verseDao(): VerseDao = _verseDao.value
}
