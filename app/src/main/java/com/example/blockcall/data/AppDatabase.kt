package com.example.blockcall.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.blockcall.data.dao.BlockDao
import com.example.blockcall.data.entity.AppSettings
import com.example.blockcall.data.entity.BlacklistEntry
import com.example.blockcall.data.entity.CallLogEntry
import com.example.blockcall.data.entity.WhitelistEntry

@Database(
    entities = [
        BlacklistEntry::class,
        WhitelistEntry::class,
        CallLogEntry::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockDao(): BlockDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "block_call_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
