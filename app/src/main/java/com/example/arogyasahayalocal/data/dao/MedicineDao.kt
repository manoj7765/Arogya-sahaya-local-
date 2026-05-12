package com.example.arogyasahayalocal.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.arogyasahayalocal.data.entity.MedicineReminder

@Dao
interface MedicineDao {
    @Insert
    fun insert(reminder: MedicineReminder): Long

    @Query("SELECT * FROM medicine_reminders WHERE active = 1 ORDER BY hourOfDay, minute, medicineName")
    fun getActiveReminders(): List<MedicineReminder>

    @Query("SELECT * FROM medicine_reminders WHERE id = :id LIMIT 1")
    fun getById(id: Int): MedicineReminder?

    @Query("UPDATE medicine_reminders SET active = 0 WHERE id = :id")
    fun deactivate(id: Int)
}
