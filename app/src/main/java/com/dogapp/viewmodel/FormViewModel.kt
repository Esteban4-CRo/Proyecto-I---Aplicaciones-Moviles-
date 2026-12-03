package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.model.Breed
import com.dogapp.model.CitaEntity
import com.dogapp.repository.CitaRepository
import com.dogapp.repository.CitaValidation
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class FormViewModel(private val repository: CitaRepository, private val saved: SavedStateHandle) :
    ViewModel() {
    val nombreLive: MutableLiveData<String> = saved.getLiveData("nombre", "")
    val propietarioLive: MutableLiveData<String> = saved.getLiveData("propietario", "")
    val telefonoLive: MutableLiveData<String> = saved.getLiveData("telefono", "")
    private val razaLive: MutableLiveData<String> = saved.getLiveData("raza", "")

    var nombre: String
        get() = nombreLive.value ?: ""
        set(v) {
            if (nombreLive.value != v) nombreLive.value = v
        }

    var raza: String
        get() = razaLive.value ?: ""
        set(v) {
            if (razaLive.value != v) razaLive.value = v
        }

    var propietario: String
        get() = propietarioLive.value ?: ""
        set(v) {
            if (propietarioLive.value != v) propietarioLive.value = v
        }

    var telefono: String
        get() = telefonoLive.value ?: ""
        set(v) {
            if (telefonoLive.value != v) telefonoLive.value = v
        }

    var sintoma: String
        get() = saved["sintoma"] ?: ""
        set(v) {
            saved["sintoma"] = v
        }

    val symptoms: List<String> = CitaValidation.symptoms

    private val _breeds = MutableLiveData<List<Breed>>(emptyList())
    val breeds: LiveData<List<Breed>> = _breeds

    private val _loadingBreeds = MutableLiveData(false)

    private val _loadingRecord = MutableLiveData(false)

    private val _busy = MutableLiveData(false)
    val busy: LiveData<Boolean> = _busy

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _completed = MutableLiveData(false)
    val completed: LiveData<Boolean> = _completed

    private val _ready = MutableLiveData(false)
    val ready: LiveData<Boolean> = _ready

    val isLoading: LiveData<Boolean> =
        MediatorLiveData(false).apply {
            val update = {
                value =
                    _busy.value == true ||
                        _loadingBreeds.value == true ||
                        _loadingRecord.value == true
            }
            addSource(_busy) { update() }
            addSource(_loadingBreeds) { update() }
            addSource(_loadingRecord) { update() }
        }

    val showRetry: LiveData<Boolean> =
        MediatorLiveData(false).apply {
            val update = {
                value = _loadingBreeds.value != true && _breeds.value.orEmpty().isEmpty()
            }
            addSource(_loadingBreeds) { update() }
            addSource(_breeds) { update() }
        }

    val canSave: LiveData<Boolean> =
        MediatorLiveData(false).apply {
            val update = { value = computeCanSave() }
            addSource(_ready) { update() }
            addSource(_busy) { update() }
            addSource(nombreLive) { update() }
            addSource(razaLive) { update() }
            addSource(propietarioLive) { update() }
            addSource(telefonoLive) { update() }
        }

    private var original: CitaEntity? = null

    init {
        loadBreeds()
    }

    private fun computeCanSave() =
        _ready.value == true &&
            _busy.value != true &&
            CitaValidation.required(nombre, raza, propietario, telefono)

    fun loadBreeds() {
        if (_loadingBreeds.value == true) return
        _loadingBreeds.value = true
        viewModelScope.launch {
            try {
                _breeds.value = repository.breeds()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "Sin conexión al catálogo. Comprueba internet y pulsa Reintentar."
            } finally {
                _loadingBreeds.value = false
            }
        }
    }

    fun initialize(id: Long) {
        if (_ready.value == true || _loadingRecord.value == true) return
        if (id == 0L) {
            _ready.value = true
            return
        }
        _loadingRecord.value = true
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
                _ready.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message ?: "No se pudo cargar la cita."
            } finally {
                _loadingRecord.value = false
            }
        }
    }

    fun retry(id: Long) {
        loadBreeds()
        initialize(id)
    }

    fun save(id: Long) {
        if (_busy.value == true || _ready.value != true) return
        if (sintoma.isBlank()) {
            _error.value = "Selecciona un síntoma"
            return
        }
        val breed =
            _breeds.value.orEmpty().firstOrNull { it.label.equals(raza.trim(), true) }
                ?: original
                    ?.takeIf { breedLabel(it.raza).equals(raza.trim(), true) }
                    ?.let { Breed(it.raza, breedLabel(it.raza)) }
        if (breed == null) {
            _error.value = "Selecciona una raza válida del listado."
            return
        }
        _busy.value = true
        // Snapshot inputs: never mix edits made while the request is in flight.
        val n = nombre
        val p = propietario
        val t = telefono
        val s = sintoma
        viewModelScope.launch {
            try {
                repository.save(id, n, breed, p, t, s)
                _completed.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _error.value = "No se guardó la cita. Revisa internet e intenta de nuevo."
            } catch (e: Exception) {
                _error.value = "No se guardó la cita. ${e.message ?: "Intenta de nuevo."}"
            } finally {
                _busy.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearCompleted() {
        _completed.value = false
    }

    companion object {
        @JvmStatic
        fun breedLabel(path: String) =
            path.replace('/', ' ').replaceFirstChar { it.uppercaseChar() }
    }
}
