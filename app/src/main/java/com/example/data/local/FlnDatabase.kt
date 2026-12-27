package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentEntity::class,
        AssessmentRecordEntity::class,
        DailyClassLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FlnDatabase : RoomDatabase() {
    abstract fun flnDao(): FlnDao

    companion object {
        @Volatile
        private var INSTANCE: FlnDatabase? = null

        fun getInstance(context: Context): FlnDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlnDatabase::class.java,
                    "fln_maths_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
