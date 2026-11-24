package com.dogapp

import android.app.Application
import androidx.room.Room
import com.dogapp.data.local.AppDatabase
import com.dogapp.data.remote.DogApi
import com.dogapp.repository.CitaRepository
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DogApplication : Application() {
    val repository by lazy {
        val database = Room.databaseBuilder(this, AppDatabase::class.java, "dogapp.db").build()
        val client =
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .callTimeout(30, TimeUnit.SECONDS)
                .build()
        val api =
            Retrofit.Builder()
                .baseUrl("https://dog.ceo/api/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DogApi::class.java)
        CitaRepository(database.citas(), api)
    }
}
