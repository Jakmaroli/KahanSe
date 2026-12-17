package com.jakmaroli.kahanse.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SenderEntity::class, StampEntity::class], version = 2, exportSchema = false)
abstract class KahanSeDatabase : RoomDatabase() {

    abstract fun senderDao(): SenderDao
    abstract fun stampDao(): StampDao

    companion object {
        @Volatile private var instance: KahanSeDatabase? = null

        fun get(context: Context): KahanSeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KahanSeDatabase::class.java,
                    "kahanse.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
