package com.dogapp

import android.app.Application
import com.dogapp.model.AppDatabase
import com.dogapp.remotedatasource.DogRemoteDataSource
import com.dogapp.repository.CitaRepository

class DogApplication : Application() {
    val repository by lazy {
        val database = AppDatabase.create(this)
        val remoteDataSource = DogRemoteDataSource()
        CitaRepository(database.citas(), remoteDataSource)
    }
}
