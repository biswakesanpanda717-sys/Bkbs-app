package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MemberFormEntity::class,
        FamilyMemberEntity::class,
        MatrimonialProfileEntity::class,
        BloodDonorEntity::class,
        BloodRequestEntity::class
    ],
    version = 2,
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `member_forms` ADD COLUMN `emailAddress` TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_member_forms_serialNumber` ON `member_forms` (`serialNumber`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_member_forms_fullName` ON `member_forms` (`fullName`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_member_forms_bloodGroup` ON `member_forms` (`bloodGroup`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_member_forms_mobileNumber` ON `member_forms` (`mobileNumber`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `family_members` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `memberFormId` INTEGER NOT NULL, `name` TEXT NOT NULL, `relation` TEXT NOT NULL, `gender` TEXT NOT NULL, `age` TEXT NOT NULL, `maritalStatus` TEXT NOT NULL, `education` TEXT NOT NULL, `occupation` TEXT NOT NULL, `bloodGroup` TEXT NOT NULL, `idNumber` TEXT NOT NULL, `mobile` TEXT NOT NULL, FOREIGN KEY(`memberFormId`) REFERENCES `member_forms`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_family_members_memberFormId` ON `family_members` (`memberFormId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_family_members_bloodGroup` ON `family_members` (`bloodGroup`)")
            }
        }

        fun getInstance(context: Context): SamajDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SamajDatabase::class.java,
                    "byasakshetra_samaj_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
