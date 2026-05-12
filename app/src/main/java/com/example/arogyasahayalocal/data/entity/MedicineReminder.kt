package com.example.arogyasahayalocal.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicine_reminders")
data class MedicineReminder(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var medicineName: String = "",
    var dosage: String = "",
    var timeLabel: String = "",
    var hourOfDay: Int = 8,
    var minute: Int = 0,
    var active: Boolean = true
)
