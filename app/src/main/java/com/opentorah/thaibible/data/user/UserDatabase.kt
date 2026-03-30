package com.opentorah.thaibible.data.user

import androidx.room.Database
import androidx.room.RoomDatabase
import com.opentorah.thaibible.data.user.dao.PinDao
import com.opentorah.thaibible.data.user.entity.Pin

@Database(entities = [Pin::class], version = 1, exportSchema = true)
abstract class UserDatabase : RoomDatabase() {
    abstract fun pinDao(): PinDao
}
