package com.example.notesapplication

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [`NoteMD.kt`::class], version = 1, exportSchema = false)
abstract class `NoteMDDatabase.kt` : RoomDatabase() {
    abstract fun noteMDDao(): `NoteMDDao.kt`

    companion object {
        @Volatile
        private var INSTANCE: `NoteMDDatabase.kt`? = null

        fun getDatabase(context: Context): `NoteMDDatabase.kt` {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    `NoteMDDatabase.kt`::class.java,
                    "note_md_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}