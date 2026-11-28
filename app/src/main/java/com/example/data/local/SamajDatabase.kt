package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MemberFormEntity::class,
        MatrimonialProfileEntity::class,
        BloodDonorEntity::class,
        BloodRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SamajDatabase : RoomDatabase() {
    abstract fun memberFormDao(): MemberFormDao
    abstract fun matrimonialDao(): MatrimonialDao
    abstract fun bloodDonorDao(): BloodDonorDao
    abstract fun bloodRequestDao(): BloodRequestDao

    companion object {
        @Volatile
        private var INSTANCE: SamajDatabase? = null

        fun getInstance(context: Context): SamajDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SamajDatabase::class.java,
                    "byasakshetra_samaj_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
