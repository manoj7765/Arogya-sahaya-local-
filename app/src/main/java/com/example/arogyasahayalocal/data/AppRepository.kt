package com.example.arogyasahayalocal.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.arogyasahayalocal.data.entity.HealthCamp
import com.example.arogyasahayalocal.data.entity.MedicineIntakeHistory
import com.example.arogyasahayalocal.data.entity.MedicineReminder
import com.example.arogyasahayalocal.data.entity.PatientProfile
import com.example.arogyasahayalocal.data.entity.VitalLog
import java.util.Calendar
import java.util.concurrent.Executors

class AppRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun getProfile(callback: (PatientProfile?) -> Unit) {
        ioExecutor.execute {
            val profile = db.profileDao().getProfile()
            mainHandler.post { callback(profile) }
        }
    }

    fun saveProfile(profile: PatientProfile, done: () -> Unit) {
        ioExecutor.execute {
            db.profileDao().save(profile)
            mainHandler.post(done)
        }
    }

    fun addReminder(reminder: MedicineReminder, callback: (MedicineReminder) -> Unit) {
        ioExecutor.execute {
            val id = db.medicineDao().insert(reminder).toInt()
            val saved = db.medicineDao().getById(id) ?: reminder.copy(id = id)
            mainHandler.post { callback(saved) }
        }
    }

    fun getReminders(callback: (List<MedicineReminder>) -> Unit) {
        ioExecutor.execute {
            val reminders = db.medicineDao().getActiveReminders()
            mainHandler.post { callback(reminders) }
        }
    }

    fun removeReminder(id: Int, done: () -> Unit) {
        ioExecutor.execute {
            db.medicineDao().deactivate(id)
            mainHandler.post(done)
        }
    }

    fun recordMedicineIntake(reminder: MedicineReminder, status: String, done: () -> Unit) {
        ioExecutor.execute {
            db.medicineIntakeHistoryDao().insert(
                MedicineIntakeHistory(
                    reminderId = reminder.id,
                    medicineName = reminder.medicineName,
                    dosage = reminder.dosage,
                    scheduledTimeLabel = "${reminder.timeLabel} ${two(reminder.hourOfDay)}:${two(reminder.minute)}",
                    status = status,
                    recordedAt = System.currentTimeMillis()
                )
            )
            mainHandler.post(done)
        }
    }

    fun getMedicineIntakeHistory(callback: (List<MedicineIntakeHistory>) -> Unit) {
        ioExecutor.execute {
            val history = db.medicineIntakeHistoryDao().getRecentHistory()
            mainHandler.post { callback(history) }
        }
    }

    fun addVitalLog(log: VitalLog, done: () -> Unit) {
        ioExecutor.execute {
            db.vitalDao().insert(log)
            mainHandler.post(done)
        }
    }

    fun getVitalLogs(callback: (List<VitalLog>) -> Unit) {
        ioExecutor.execute {
            val logs = db.vitalDao().getAll()
            mainHandler.post { callback(logs) }
        }
    }

    fun getSevenDayVitalLogs(callback: (List<VitalLog>) -> Unit) {
        ioExecutor.execute {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -6)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val logs = db.vitalDao().getSince(calendar.timeInMillis)
            mainHandler.post { callback(logs) }
        }
    }

    fun seedAndGetHealthCamps(callback: (List<HealthCamp>) -> Unit) {
        ioExecutor.execute {
            if (db.healthCampDao().count() == 0) {
                db.healthCampDao().insertAll(createSampleCamps())
            }
            val camps = db.healthCampDao().getAll()
            mainHandler.post { callback(camps) }
        }
    }

    private fun createSampleCamps(): List<HealthCamp> {
        return listOf(
            camp("Village wellness camp", "Primary Health Centre", 3),
            camp("Diabetes and BP screening", "Panchayat Hall", 10),
            camp("ASHA follow-up round", "Ward 2 community point", 17),
            camp("Senior citizen medicine review", "Sub-centre clinic", 24)
        )
    }

    private fun camp(title: String, location: String, daysFromToday: Int): HealthCamp {
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, daysFromToday)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return HealthCamp(title = title, location = location, campDate = calendar.timeInMillis)
    }

    private fun two(value: Int): String = if (value < 10) "0$value" else value.toString()
}
