package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.dogapp.model.CitaEntity
import com.dogapp.repository.CitaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CitasViewModel(private val repository: CitaRepository) : ViewModel() {
    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    val citas: LiveData<List<CitaEntity>> =
        repository.citas
            .catch { _error.postValue("No se pudo leer la agenda.") }
            .asLiveData(viewModelScope.coroutineContext)

    private val _deleting = MutableLiveData(false)
    val deleting: LiveData<Boolean> = _deleting

    private val _deleted = MutableLiveData(false)
    val deleted: LiveData<Boolean> = _deleted

    private var observedCitaId: Long? = null
    private var observedCita: LiveData<CitaEntity?>? = null

    fun cita(id: Long): LiveData<CitaEntity?> {
        if (observedCitaId != id || observedCita == null) {
            observedCitaId = id
            observedCita =
                repository
                    .observe(id)
                    .catch { _error.postValue("No se pudo cargar la cita.") }
                    .asLiveData(viewModelScope.coroutineContext)
        }
        return observedCita!!
    }

    fun delete(id: Long) {
        if (_deleting.value == true) return
        _deleting.value = true
        viewModelScope.launch {
            try {
                repository.delete(id)
                _deleted.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No se pudo eliminar la cita. Intenta de nuevo."
            } finally {
                _deleting.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
