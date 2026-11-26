package com.dogapp.ui

import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.dogapp.DogApplication
import com.dogapp.repository.AuthRepository
import com.dogapp.repository.CitaRepository
import com.dogapp.viewmodel.AuthViewModel
import com.dogapp.viewmodel.CitasViewModel
import com.dogapp.viewmodel.FormViewModel

fun Fragment.repository() = (requireActivity().application as DogApplication).repository

fun Fragment.authRepository() = (requireActivity().application as DogApplication).authRepository

class DogViewModelFactory(
    private val repository: CitaRepository? = null,
    private val authRepository: AuthRepository? = null,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(requireNotNull(authRepository))
            modelClass.isAssignableFrom(FormViewModel::class.java) ->
                FormViewModel(requireNotNull(repository), extras.createSavedStateHandle())
            modelClass.isAssignableFrom(CitasViewModel::class.java) ->
                CitasViewModel(requireNotNull(repository))
            else -> error("Unknown ViewModel: $modelClass")
        }
            as T
}
