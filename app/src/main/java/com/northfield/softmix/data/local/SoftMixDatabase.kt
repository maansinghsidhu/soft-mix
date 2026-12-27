package com.northfield.softmix.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RigPresetEntity::class,
        WashQuoteEntity::class,
        AiAdvisoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SoftMixDatabase : RoomDatabase() {
    abstract fun rigPresetDao(): RigPresetDao
    abstract fun washQuoteDao(): WashQuoteDao
    abstract fun aiAdvisoryDao(): AiAdvisoryDao

    companion object {
        @Volatile
        private var instance: SoftMixDatabase? = null

        fun getInstance(context: Context): SoftMixDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SoftMixDatabase::class.java,
                    "softmix_field.db",
                ).build().also { instance = it }
            }
        }
    }
}
