package com.example.arogyasahayalocal.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.arogyasahayalocal.data.entity.HealthCamp

@Dao
interface HealthCampDao {
    @Insert
    fun insertAll(camps: List<HealthCamp>)

    @Query("SELECT COUNT(*) FROM health_camps")
    fun count(): Int

    @Query("SELECT * FROM health_camps ORDER BY campDate ASC")
    fun getAll(): List<HealthCamp>
}
