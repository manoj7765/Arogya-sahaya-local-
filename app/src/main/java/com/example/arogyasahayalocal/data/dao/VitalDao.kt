package com.example.arogyasahayalocal.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.arogyasahayalocal.data.entity.VitalLog

@Dao
interface VitalDao {
    @Insert
    fun insert(log: VitalLog)

    @Query("SELECT * FROM vital_logs ORDER BY loggedAt DESC")
    fun getAll(): List<VitalLog>

    @Query("SELECT * FROM vital_logs WHERE loggedAt >= :fromTime ORDER BY loggedAt ASC")
    fun getSince(fromTime: Long): List<VitalLog>
}
