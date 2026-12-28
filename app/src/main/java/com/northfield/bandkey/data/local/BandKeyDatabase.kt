package com.northfield.bandkey.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExamAttemptEntity::class,
        SubelementStatEntity::class,
        AntennaBuildEntity::class,
        AiTutorNoteEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BandKeyDatabase : RoomDatabase() {
    abstract fun examAttemptDao(): ExamAttemptDao

    abstract fun subelementStatDao(): SubelementStatDao

    abstract fun antennaBuildDao(): AntennaBuildDao

    abstract fun aiTutorNoteDao(): AiTutorNoteDao

    companion object {
        @Volatile
        private var instance: BandKeyDatabase? = null

        fun getInstance(context: Context): BandKeyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BandKeyDatabase::class.java,
                    "bandkey_field_manual.db",
                ).build().also { instance = it }
            }
        }
    }
}
