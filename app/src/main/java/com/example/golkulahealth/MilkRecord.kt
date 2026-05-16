package com.example.golkulahealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk_table")
data class MilkRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cattleName: String,
    val date: String,
    val morningMilk: Float,
    val eveningMilk: Float,
    val totalMilk: Float
)