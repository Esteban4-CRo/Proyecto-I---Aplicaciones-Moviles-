package com.dogapp

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Optional external-service smoke check; deterministic tests do not depend on Dog CEO uptime. */
@RunWith(AndroidJUnit4::class)
class LiveApiSmokeTest {
    @Test fun catalogAndBreedPhotoOnAndroid() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveApi") == "true")
        val app = ApplicationProvider.getApplicationContext<DogApplication>()
        val repository = app.repository
        val breed = repository.breeds().first { it.path == "akita" }
        val id = repository.save(0, "API Smoke", breed, "Test", "123", "No come")
        try {
            val saved = repository.get(id)!!
            assertEquals("akita", saved.raza)
            assertTrue(saved.imagenUrl.startsWith("https://images.dog.ceo/breeds/akita/"))
        } finally { repository.delete(id) }
    }
}
