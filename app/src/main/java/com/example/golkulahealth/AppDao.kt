package com.example.golkulahealth

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AppDao {
    @Insert
    suspend fun insertCattle(cattle: Cattle)
    @Query("SELECT * FROM cattle_table")
    suspend fun getAllCattle(): List<Cattle>
    @Delete
    suspend fun deleteCattle(cattle: Cattle)

    @Insert
    suspend fun insertMilkRecord(record: MilkRecord)
    @Query("SELECT * FROM milk_table")
    suspend fun getAllMilkRecords(): List<MilkRecord>
    @Delete
    suspend fun deleteMilkRecord(record: MilkRecord)

    @Insert
    suspend fun insertVaccination(vaccination: Vaccination)
    @Query("SELECT * FROM vaccination_table")
    suspend fun getAllVaccinations(): List<Vaccination>
    @Delete
    suspend fun deleteVaccination(vaccination: Vaccination)
}