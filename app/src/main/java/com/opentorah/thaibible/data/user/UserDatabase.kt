package com.opentorah.thaibible.data.user

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.opentorah.thaibible.data.user.dao.PinDao
import com.opentorah.thaibible.data.user.entity.Pin

@Database(entities = [Pin::class], version = 2, exportSchema = true)
abstract class UserDatabase : RoomDatabase() {
    abstract fun pinDao(): PinDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pins ADD COLUMN color TEXT NOT NULL DEFAULT '#2196F3'")
            }
        }
    }
}
