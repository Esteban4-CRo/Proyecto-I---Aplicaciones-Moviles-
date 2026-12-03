package com.dogapp.view

import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.dogapp.DogApplication
import com.dogapp.repository.CitaRepository
import com.dogapp.viewmodel.CitasViewModel
import com.dogapp.viewmodel.FormViewModel

fun Fragment.repository() = (requireActivity().application as DogApplication).repository

class DogViewModelFactory(private val repository: CitaRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        when {
            modelClass.isAssignableFrom(FormViewModel::class.java) ->
                FormViewModel(repository, extras.createSavedStateHandle())
            modelClass.isAssignableFrom(CitasViewModel::class.java) -> CitasViewModel(repository)
            else -> error("Unknown ViewModel: $modelClass")
        }
            as T
}
