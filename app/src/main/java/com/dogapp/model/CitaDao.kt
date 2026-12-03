package com.dogapp.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDao {
    @Query("SELECT * FROM citas ORDER BY id ASC") fun observeAll(): Flow<List<CitaEntity>>

    @Query("SELECT * FROM citas WHERE id = :id") fun observe(id: Long): Flow<CitaEntity?>

    @Query("SELECT * FROM citas WHERE id = :id") suspend fun get(id: Long): CitaEntity?

    @Insert suspend fun insert(cita: CitaEntity): Long

    @Update suspend fun update(cita: CitaEntity): Int

    @Query("DELETE FROM citas WHERE id = :id") suspend fun delete(id: Long): Int
}
