package com.dogapp.repository

import com.dogapp.model.Breed
import com.dogapp.model.CitaDao
import com.dogapp.model.CitaEntity
import com.dogapp.remotedatasource.DogRemoteDataSource
import java.util.Locale

object CitaValidation {
    val symptoms =
        listOf(
            "Solo duerme",
            "No come",
            "Fractura extremidad",
            "Tiene pulgas",
            "Tiene garrapatas",
            "Bota demasiado pelo",
        )

    fun required(nombre: String, raza: String, propietario: String, telefono: String) =
        listOf(nombre, raza, propietario, telefono).all { it.isNotBlank() }

    fun valid(nombre: String, propietario: String, telefono: String) =
        nombre.trim().length in 1..15 &&
            propietario.trim().length in 1..30 &&
            telefono.matches(Regex("[0-9]{1,10}"))
}

class CitaRepository(
    private val dao: CitaDao,
    private val remoteDataSource: DogRemoteDataSource,
) {
    val citas = dao.observeAll()

    fun observe(id: Long) = dao.observe(id)

    suspend fun get(id: Long) = dao.get(id)

    suspend fun breeds(): List<Breed> {
        val response = remoteDataSource.getBreeds()
        check(response.status == "success") { "No se pudo obtener el catálogo de razas." }
        return response.message
            .flatMap { (parent, children) ->
                listOf(Breed(parent, parent.replaceFirstChar { it.titlecase(Locale.ROOT) })) +
                    children.map { child ->
                        Breed(
                            "$parent/$child",
                            "$parent $child".replaceFirstChar { it.titlecase(Locale.ROOT) },
                        )
                    }
            }
            .sortedBy { it.label }
    }

    // Fetch before writing: failed network requests never leave a partial appointment.
    suspend fun save(
        id: Long,
        nombre: String,
        breed: Breed,
        propietario: String,
        telefono: String,
        sintoma: String,
    ): Long {
        require(CitaValidation.valid(nombre, propietario, telefono)) {
            "Revisa los datos del paciente."
        }
        require(sintoma in CitaValidation.symptoms) { "Selecciona un síntoma" }
        require(breed.path.matches(Regex("[a-z]+(/[a-z]+)?"))) {
            "Selecciona una raza del listado."
        }
        val previous =
            if (id != 0L) requireNotNull(dao.get(id)) { "La cita ya no existe." } else null
        val photo =
            if (previous?.raza == breed.path) previous.imagenUrl
            else {
                val response = remoteDataSource.getRandomImage(breed.path)
                check(response.status == "success" && response.message.startsWith("https://")) {
                    "No se pudo obtener la foto. Intenta de nuevo."
                }
                response.message
            }
        val cita =
            CitaEntity(id, nombre.trim(), breed.path, propietario.trim(), telefono, sintoma, photo)
        return if (id == 0L) dao.insert(cita)
        else {
            check(dao.update(cita) == 1) { "La cita ya no existe." }
            id
        }
    }

    suspend fun delete(id: Long) {
        check(dao.delete(id) == 1) { "La cita ya no existe." }
    }
}
