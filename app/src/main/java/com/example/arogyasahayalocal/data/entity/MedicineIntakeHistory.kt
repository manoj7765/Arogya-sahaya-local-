package com.example.arogyasahayalocal.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicine_intake_history")
data class MedicineIntakeHistory(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var reminderId: Int = 0,
    var medicineName: String = "",
    var dosage: String = "",
    var scheduledTimeLabel: String = "",
    var status: String = "",
    var recordedAt: Long = 0L
)
