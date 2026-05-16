package com.example.golkulahealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vaccination_table")
data class Vaccination(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cattleName: String,
    val vaccineName: String,
    val dateGiven: String,
    val nextDue: String
)