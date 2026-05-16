package com.example.golkulahealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk")
data class MilkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cattleName: String,
    val date: String,
    val morning: Float,
    val evening: Float,
    val total: Float
)