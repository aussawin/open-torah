package com.opentorah.thaibible

import android.app.Application
import androidx.room.Room
import com.opentorah.thaibible.data.bible.BibleDatabase
import com.opentorah.thaibible.data.preferences.UserPreferences
import com.opentorah.thaibible.data.repository.BibleRepository
import com.opentorah.thaibible.data.repository.PinRepository
import com.opentorah.thaibible.data.user.UserDatabase

class App : Application() {
    lateinit var bibleDatabase: BibleDatabase
    lateinit var userDatabase: UserDatabase
    lateinit var bibleRepository: BibleRepository
    lateinit var pinRepository: PinRepository
    lateinit var userPreferences: UserPreferences

    override fun onCreate() {
        super.onCreate()
        bibleDatabase = Room.databaseBuilder(this, BibleDatabase::class.java, "THSV.db")
            .createFromAsset("databases/THSV.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
        userDatabase = Room.databaseBuilder(this, UserDatabase::class.java, "user.db")
            .addMigrations(UserDatabase.MIGRATION_1_2)
            .fallbackToDestructiveMigration(dropAllTables = false)
            .build()
        bibleRepository = BibleRepository(bibleDatabase)
        pinRepository = PinRepository(userDatabase.pinDao(), bibleRepository)
        userPreferences = UserPreferences(this)
    }
}
