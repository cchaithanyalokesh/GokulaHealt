package com.example.golkulahealth

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface VaccinationDao {
    @Insert
    suspend fun insert(vaccination: VaccinationEntity)

    @Query("SELECT * FROM vaccination")
    suspend fun getAll(): List<VaccinationEntity>

    @Delete
    suspend fun delete(vaccination: VaccinationEntity)
}