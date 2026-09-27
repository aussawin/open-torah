package com.opentorah.thaibible.`data`.user

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.opentorah.thaibible.`data`.user.dao.PinDao
import com.opentorah.thaibible.`data`.user.dao.PinDao_Impl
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
public class UserDatabase_Impl : UserDatabase() {
  private val _pinDao: Lazy<PinDao> = lazy {
    PinDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2,
        "6caf03b9c8b7d8f5958b7c12fd850fe9", "26cd345472aa4f3898c84aabb22bf193") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `pins` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `book_no` INTEGER NOT NULL, `chapter_no` INTEGER NOT NULL, `verse_start` INTEGER NOT NULL, `verse_end` INTEGER NOT NULL, `note` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `color` TEXT NOT NULL DEFAULT '#2196F3')")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_pins_book_no_chapter_no_verse_start_verse_end` ON `pins` (`book_no`, `chapter_no`, `verse_start`, `verse_end`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '6caf03b9c8b7d8f5958b7c12fd850fe9')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `pins`")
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
        val _columnsPins: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPins.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPins.put("book_no", TableInfo.Column("book_no", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPins.put("chapter_no", TableInfo.Column("chapter_no", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPins.put("verse_start", TableInfo.Column("verse_start", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPins.put("verse_end", TableInfo.Column("verse_end", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPins.put("note", TableInfo.Column("note", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPins.put("created_at", TableInfo.Column("created_at", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPins.put("color", TableInfo.Column("color", "TEXT", true, 0, "'#2196F3'",
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPins: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPins: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPins.add(TableInfo.Index("index_pins_book_no_chapter_no_verse_start_verse_end",
            true, listOf("book_no", "chapter_no", "verse_start", "verse_end"), listOf("ASC", "ASC",
            "ASC", "ASC")))
        val _infoPins: TableInfo = TableInfo("pins", _columnsPins, _foreignKeysPins, _indicesPins)
        val _existingPins: TableInfo = read(connection, "pins")
        if (!_infoPins.equals(_existingPins)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |pins(com.opentorah.thaibible.data.user.entity.Pin).
              | Expected:
              |""".trimMargin() + _infoPins + """
              |
              | Found:
              |""".trimMargin() + _existingPins)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "pins")
  }

  public override fun clearAllTables() {
    super.performClear(false, "pins")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(PinDao::class, PinDao_Impl.getRequiredConverters())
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

  public override fun pinDao(): PinDao = _pinDao.value
}
