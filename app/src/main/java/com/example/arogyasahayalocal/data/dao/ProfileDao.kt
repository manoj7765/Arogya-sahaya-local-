package com.example.arogyasahayalocal.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.arogyasahayalocal.data.entity.PatientProfile

@Dao
interface ProfileDao {
    @Query("SELECT * FROM patient_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): PatientProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun save(profile: PatientProfile)
}
