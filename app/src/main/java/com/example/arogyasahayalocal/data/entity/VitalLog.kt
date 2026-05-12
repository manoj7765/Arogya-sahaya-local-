package com.example.arogyasahayalocal.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vital_logs")
data class VitalLog(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var loggedAt: Long = 0L,
    var systolicBp: Int = 0,
    var diastolicBp: Int = 0,
    var heartRate: Int = 0,
    var glucose: Int = 0
)
