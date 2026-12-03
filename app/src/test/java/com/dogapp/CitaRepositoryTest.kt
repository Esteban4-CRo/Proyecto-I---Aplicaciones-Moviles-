package com.dogapp

import com.dogapp.model.Breed
import com.dogapp.model.CitaDao
import com.dogapp.model.CitaEntity
import com.dogapp.remotedatasource.BreedsResponse
import com.dogapp.remotedatasource.DogApi
import com.dogapp.remotedatasource.DogRemoteDataSource
import com.dogapp.remotedatasource.ImageResponse
import com.dogapp.repository.CitaRepository
import com.dogapp.repository.CitaValidation
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class MemoryDao : CitaDao {
    val rows = MutableStateFlow<List<CitaEntity>>(emptyList())
    private var next = 1L

    override fun observeAll() = rows

    override fun observe(id: Long) = rows.map { rows -> rows.find { it.id == id } }

    override suspend fun get(id: Long) = rows.value.find { it.id == id }

    override suspend fun insert(cita: CitaEntity): Long {
        val id = next++
        rows.value += cita.copy(id = id)
        return id
    }

    override suspend fun update(cita: CitaEntity): Int {
        if (get(cita.id) == null) return 0
        rows.value = rows.value.map { if (it.id == cita.id) cita else it }
        return 1
    }

    override suspend fun delete(id: Long): Int {
        val exists = get(id) != null
        rows.value = rows.value.filterNot { it.id == id }
        return if (exists) 1 else 0
    }
}

class FakeDogApi : DogApi {
    var calls = 0
    var offline = false

    override suspend fun breeds() =
        BreedsResponse(mapOf("hound" to listOf("afghan"), "akita" to emptyList()), "success")

    override suspend fun image(breed: String): ImageResponse {
        calls++
        if (offline) throw IOException("offline")
        return ImageResponse("https://images.dog.ceo/$breed/test.jpg", "success")
    }
}

class CitaRepositoryTest {
    private val dao = MemoryDao()
    private val api = FakeDogApi()
    private val remoteDataSource = DogRemoteDataSource(api)
    private val repository = CitaRepository(dao, remoteDataSource)

    private suspend fun save(id: Long = 0, breed: String = "akita", symptom: String = "No come") =
        repository.save(id, "  Luna  ", Breed(breed, breed), " Ana ", "3001234567", symptom)

    @Test
    fun `create stores all fields with generated turn`() = runTest {
        val id = save()
        val saved = dao.get(id)!!
        assertEquals(1L, id)
        assertEquals("Luna", saved.nombre)
        assertEquals("Ana", saved.propietario)
        assertEquals("3001234567", saved.telefono)
        assertEquals("No come", saved.sintoma)
        assertEquals("https://images.dog.ceo/akita/test.jpg", saved.imagenUrl)
    }

    @Test
    fun `same breed edit keeps turn photo and symptom offline`() = runTest {
        val id = save()
        val photo = dao.get(id)!!.imagenUrl
        api.offline = true
        repository.save(id, "Sol", Breed("akita", "Akita"), "Luis", "123", "No come")
        assertEquals(id, dao.get(id)!!.id)
        assertEquals("Sol", dao.get(id)!!.nombre)
        assertEquals(photo, dao.get(id)!!.imagenUrl)
        assertEquals(1, api.calls)
    }

    @Test
    fun `breed change replaces image but keeps turn`() = runTest {
        val id = save()
        save(id, "hound/afghan")
        assertEquals("hound/afghan", dao.get(id)!!.raza)
        assertEquals("https://images.dog.ceo/hound/afghan/test.jpg", dao.get(id)!!.imagenUrl)
        assertEquals(2, api.calls)
        assertEquals(1, dao.rows.value.size)
    }

    @Test
    fun `failed photo does not create partial appointment`() = runTest {
        api.offline = true
        try {
            save()
            fail("Expected network failure")
        } catch (_: IOException) {}
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `failed edit leaves original intact`() = runTest {
        val id = save()
        val before = dao.get(id)
        api.offline = true
        try {
            save(id, "beagle")
            fail("Expected network failure")
        } catch (_: IOException) {}
        assertEquals(before, dao.get(id))
    }

    @Test
    fun `missing symptom cannot write or fetch photo`() = runTest {
        try {
            save(symptom = "")
            fail("Expected validation failure")
        } catch (_: IllegalArgumentException) {}
        assertEquals(0, api.calls)
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `deleting removes only selected record and IDs are not reused`() = runTest {
        val first = save()
        val second = save()
        repository.delete(first)
        val third = save()
        assertNull(dao.get(first))
        assertNotNull(dao.get(second))
        assertTrue(third > second)
    }

    @Test
    fun `missing appointment cannot be recreated by editing`() = runTest {
        try {
            save(200)
            fail("Expected missing appointment")
        } catch (_: IllegalArgumentException) {}
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `breeds include valid subbreed path sorted by label`() = runTest {
        assertEquals(listOf("akita", "hound", "hound/afghan"), repository.breeds().map { it.path })
    }

    @Test
    fun `required fields reject whitespace`() {
        assertFalse(CitaValidation.required(" ", "Akita", "Ana", "123"))
        assertTrue(CitaValidation.required("Luna", "Akita", "Ana", "123"))
    }

    @Test
    fun `length and numeric constraints are enforced in repository layer`() {
        assertFalse(CitaValidation.valid("a".repeat(16), "Ana", "123"))
        assertFalse(CitaValidation.valid("Luna", "a".repeat(31), "123"))
        assertFalse(CitaValidation.valid("Luna", "Ana", "12345678901"))
        assertFalse(CitaValidation.valid("Luna", "Ana", "+57abc"))
        assertTrue(CitaValidation.valid("a".repeat(15), "a".repeat(30), "1234567890"))
    }
}
