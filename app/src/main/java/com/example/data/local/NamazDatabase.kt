package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TrustedContactEntity::class, BlockedCallEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NamazDatabase : RoomDatabase() {
    abstract fun trustedContactDao(): TrustedContactDao
    abstract fun blockedCallDao(): BlockedCallDao

    companion object {
        @Volatile
        private var INSTANCE: NamazDatabase? = null

        fun getInstance(context: Context): NamazDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NamazDatabase::class.java,
                    "namazguard.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
