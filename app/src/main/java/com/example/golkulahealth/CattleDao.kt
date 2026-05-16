package com.example.golkulahealth

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CattleDao {
    @Insert
    suspend fun insert(cattle: CattleEntity)

    @Query("SELECT * FROM cattle")
    suspend fun getAll(): List<CattleEntity>

    @Delete
    suspend fun delete(cattle: CattleEntity)
}