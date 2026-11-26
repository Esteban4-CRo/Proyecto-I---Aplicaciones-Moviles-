package com.dogapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.repository.CitaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CitasViewModel(val repository: CitaRepository) : ViewModel() {
    val error = MutableStateFlow<String?>(null)
    val citas =
        repository.citas
            .catch { error.value = "No se pudo leer la agenda." }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val deleting = MutableStateFlow(false)
    val deleted = MutableStateFlow(false)

    fun delete(id: String) {
        if (deleting.value || id.isBlank()) return
        deleting.value = true
        viewModelScope.launch {
            try {
                repository.delete(id)
                deleted.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "No se pudo eliminar la cita. Intenta de nuevo."
            } finally {
                deleting.value = false
            }
        }
    }
}
