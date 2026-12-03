package com.dogapp.remotedatasource

import retrofit2.http.GET
import retrofit2.http.Path

data class BreedsResponse(val message: Map<String, List<String>>, val status: String)

data class ImageResponse(val message: String, val status: String)

interface DogApi {
    @GET("breeds/list/all") suspend fun breeds(): BreedsResponse

    @GET("breed/{breed}/images/random")
    suspend fun image(@Path("breed", encoded = true) breed: String): ImageResponse
}
