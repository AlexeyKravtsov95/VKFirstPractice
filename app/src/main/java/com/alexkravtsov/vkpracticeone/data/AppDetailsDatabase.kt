package com.alexkravtsov.vkpracticeone.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [AppDetailsEntity::class], version = 1, exportSchema = false)
abstract class AppDetailsDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}
