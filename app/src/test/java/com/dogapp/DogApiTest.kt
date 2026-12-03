package com.dogapp

import com.dogapp.remotedatasource.DogApi
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DogApiTest {
    @Test
    fun `Retrofit maps catalog and requests correct breed-specific routes`() = runTest {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setBody("""{"status":"success","message":{"akita":[],"hound":["afghan"]}}""")
            )
            server.enqueue(
                MockResponse()
                    .setBody("""{"status":"success","message":"https://images.dog.ceo/a.jpg"}""")
            )
            server.enqueue(
                MockResponse()
                    .setBody("""{"status":"success","message":"https://images.dog.ceo/b.jpg"}""")
            )
            val api =
                Retrofit.Builder()
                    .baseUrl(server.url("/api/"))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(DogApi::class.java)
            assertEquals(listOf("afghan"), api.breeds().message["hound"])
            assertEquals("/api/breeds/list/all", server.takeRequest().path)
            api.image("akita")
            assertEquals("/api/breed/akita/images/random", server.takeRequest().path)
            api.image("hound/afghan")
            assertEquals("/api/breed/hound/afghan/images/random", server.takeRequest().path)
        }
    }
}
