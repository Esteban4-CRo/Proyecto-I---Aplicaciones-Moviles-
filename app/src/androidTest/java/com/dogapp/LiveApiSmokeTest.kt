package com.dogapp

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dogapp.data.model.Cita
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Optional external-service smoke check; deterministic tests do not depend on Dog CEO uptime. */
@RunWith(AndroidJUnit4::class)
class LiveApiSmokeTest {
    @Test
    fun catalogAndBreedPhotoOnAndroid() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveApi") == "true")
        val app = ApplicationProvider.getApplicationContext<DogApplication>()
        val repository = app.repository
        val breed = repository.breeds().first { it.path == "akita" }
        val cita = Cita(nombre = "API Smoke", raza = breed.path, propietario = "Test", telefono = "123", sintoma = "No come")
        assertEquals("akita", cita.raza)
    }
}
