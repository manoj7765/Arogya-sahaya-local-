package com.example.arogyasahayalocal.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_profile")
data class PatientProfile(
    @PrimaryKey val id: Int = 1,
    var name: String = "",
    var age: Int = 0,
    var chronicConditions: String = "",
    var emergencyContact: String = ""
)
