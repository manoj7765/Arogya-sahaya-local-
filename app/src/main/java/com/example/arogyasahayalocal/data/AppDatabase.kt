package com.example.arogyasahayalocal.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.arogyasahayalocal.data.dao.HealthCampDao
import com.example.arogyasahayalocal.data.dao.MedicineIntakeHistoryDao
import com.example.arogyasahayalocal.data.dao.MedicineDao
import com.example.arogyasahayalocal.data.dao.ProfileDao
import com.example.arogyasahayalocal.data.dao.VitalDao
import com.example.arogyasahayalocal.data.entity.HealthCamp
import com.example.arogyasahayalocal.data.entity.MedicineIntakeHistory
import com.example.arogyasahayalocal.data.entity.MedicineReminder
import com.example.arogyasahayalocal.data.entity.PatientProfile
import com.example.arogyasahayalocal.data.entity.VitalLog

@Database(
    entities = [
        PatientProfile::class,
        MedicineReminder::class,
        MedicineIntakeHistory::class,
        VitalLog::class,
        HealthCamp::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun medicineDao(): MedicineDao
    abstract fun medicineIntakeHistoryDao(): MedicineIntakeHistoryDao
    abstract fun vitalDao(): VitalDao
    abstract fun healthCampDao(): HealthCampDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS medicine_intake_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        reminderId INTEGER NOT NULL,
                        medicineName TEXT NOT NULL,
                        dosage TEXT NOT NULL,
                        scheduledTimeLabel TEXT NOT NULL,
                        status TEXT NOT NULL,
                        recordedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "arogya_sahaya_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
