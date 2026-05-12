package com.example.arogyasahayalocal.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.arogyasahayalocal.data.entity.MedicineIntakeHistory

@Dao
interface MedicineIntakeHistoryDao {
    @Insert
    fun insert(history: MedicineIntakeHistory)

    @Query("SELECT * FROM medicine_intake_history ORDER BY recordedAt DESC LIMIT 20")
    fun getRecentHistory(): List<MedicineIntakeHistory>
}
