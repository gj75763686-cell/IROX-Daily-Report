package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SentReportEntity::class], version = 1, exportSchema = false)
abstract class IroxDatabase : RoomDatabase() {
    abstract fun sentReportDao(): SentReportDao

    companion object {
        @Volatile
        private var INSTANCE: IroxDatabase? = null

        fun getInstance(context: Context): IroxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IroxDatabase::class.java,
                    "irox_reports.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
