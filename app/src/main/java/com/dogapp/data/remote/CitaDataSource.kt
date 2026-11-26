package com.dogapp.data.remote

import com.dogapp.data.model.Cita
import kotlinx.coroutines.flow.Flow

interface CitaDataSource {
    fun observeAll(): Flow<List<Cita>>

    fun observe(id: String): Flow<Cita?>

    suspend fun get(id: String): Cita?

    suspend fun insert(cita: Cita): String

    suspend fun update(cita: Cita)

    suspend fun delete(id: String)
}
