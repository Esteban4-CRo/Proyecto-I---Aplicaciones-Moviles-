package com.dogapp.remotedatasource

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DogRemoteDataSource(private val api: DogApi = createApi()) {
    suspend fun getBreeds(): BreedsResponse = api.breeds()

    suspend fun getRandomImage(breed: String): ImageResponse = api.image(breed)

    companion object {
        private const val BASE_URL = "https://dog.ceo/api/"

        fun createApi(): DogApi {
            val client =
                OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .callTimeout(30, TimeUnit.SECONDS)
                    .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DogApi::class.java)
        }
    }
}
