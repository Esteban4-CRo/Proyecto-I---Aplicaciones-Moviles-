package com.dogapp

import android.app.Application
import com.dogapp.data.remote.DogApi
import com.dogapp.data.remote.FirebaseAuthDataSource
import com.dogapp.data.remote.FirestoreCitaDataSource
import com.dogapp.repository.AuthRepository
import com.dogapp.repository.CitaRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DogApplication : Application() {
    val authRepository by lazy {
        AuthRepository(FirebaseAuthDataSource(FirebaseAuth.getInstance()))
    }

    val repository by lazy {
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
        val dataSource =
            FirestoreCitaDataSource(
                FirebaseFirestore.getInstance(),
                FirebaseAuth.getInstance(),
            )
        CitaRepository(dataSource, api)
    }
}
