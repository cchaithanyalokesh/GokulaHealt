package com.example.golkulahealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cattle_table")
data class Cattle(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val breed: String,
    val age: String,
    val tagId: String
)