package com.dogapp.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.data.local.CitaEntity
import com.dogapp.repository.*
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class FormViewModel(private val repository: CitaRepository, private val saved: SavedStateHandle) :
    ViewModel() {
    var nombre: String
        get() = saved["nombre"] ?: ""
        set(v) {
            saved["nombre"] = v
        }

    var raza: String
        get() = saved["raza"] ?: ""
        set(v) {
            saved["raza"] = v
        }

    var propietario: String
        get() = saved["propietario"] ?: ""
        set(v) {
            saved["propietario"] = v
        }

    var telefono: String
        get() = saved["telefono"] ?: ""
        set(v) {
            saved["telefono"] = v
        }

    var sintoma: String
        get() = saved["sintoma"] ?: ""
        set(v) {
            saved["sintoma"] = v
        }

    val breeds = MutableStateFlow<List<Breed>>(emptyList())
    val loadingBreeds = MutableStateFlow(false)
    val loadingRecord = MutableStateFlow(false)
    val busy = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    val completed = MutableStateFlow(false)
    val ready = MutableStateFlow(false)
    private var original: CitaEntity? = null

    init {
        loadBreeds()
    }

    fun loadBreeds() {
        if (loadingBreeds.value) return
        loadingBreeds.value = true
        viewModelScope.launch {
            try {
                breeds.value = repository.breeds()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = "Sin conexión al catálogo. Comprueba internet y pulsa Reintentar."
            } finally {
                loadingBreeds.value = false
            }
        }
    }

    fun initialize(id: Long) {
        if (ready.value || loadingRecord.value) return
        if (id == 0L) {
            ready.value = true
            return
        }
        loadingRecord.value = true
        viewModelScope.launch {
            try {
                original = requireNotNull(repository.get(id)) { "La cita ya no existe." }
                if (saved.get<Boolean>("initialized") != true) {
                    original!!.let {
                        nombre = it.nombre
                        raza = breedLabel(it.raza)
                        propietario = it.propietario
                        telefono = it.telefono
                        sintoma = it.sintoma
                    }
                    saved["initialized"] = true
                }
                ready.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = e.message ?: "No se pudo cargar la cita."
            } finally {
                loadingRecord.value = false
            }
        }
    }

    fun save(id: Long) {
        if (busy.value || !ready.value) return
        if (sintoma.isBlank()) {
            error.value = "Selecciona un síntoma"
            return
        }
        val breed =
            breeds.value.firstOrNull { it.label.equals(raza.trim(), true) }
                ?: original
                    ?.takeIf { breedLabel(it.raza).equals(raza.trim(), true) }
                    ?.let { Breed(it.raza, breedLabel(it.raza)) }
        if (breed == null) {
            error.value = "Selecciona una raza válida del listado."
            return
        }
        busy.value = true
        // Snapshot inputs: never mix edits made while the request is in flight.
        val n = nombre
        val p = propietario
        val t = telefono
        val s = sintoma
        viewModelScope.launch {
            try {
                repository.save(id, n, breed, p, t, s)
                completed.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                error.value = "No se guardó la cita. Revisa internet e intenta de nuevo."
            } catch (e: Exception) {
                error.value = "No se guardó la cita. ${e.message ?: "Intenta de nuevo."}"
            } finally {
                busy.value = false
            }
        }
    }

    companion object {
        fun breedLabel(path: String) =
            path.replace('/', ' ').replaceFirstChar { it.uppercaseChar() }
    }
}
