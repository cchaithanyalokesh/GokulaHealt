package com.example.golkulahealth

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MilkDao {
    @Insert
    suspend fun insert(milk: MilkEntity)

    @Query("SELECT * FROM milk")
    suspend fun getAll(): List<MilkEntity>

    @Query("SELECT * FROM milk WHERE cattleName = :name")
    suspend fun getByName(name: String): List<MilkEntity>

    @Delete
    suspend fun delete(milk: MilkEntity)
}