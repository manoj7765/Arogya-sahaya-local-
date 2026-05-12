package com.example.arogyasahayalocal.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_camps")
data class HealthCamp(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var title: String = "",
    var location: String = "",
    var campDate: Long = 0L
)
