package com.dogapp.ui

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import coil.load
import com.dogapp.R
import com.dogapp.databinding.FragmentDetailBinding
import com.dogapp.viewmodel.CitasViewModel
import com.dogapp.viewmodel.FormViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class DetailFragment : Fragment(R.layout.fragment_detail) {
    private val model: CitasViewModel by viewModels { DogViewModelFactory(repository()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentDetailBinding.bind(view)
        val id = requireArguments().getLong("citaId")
        b.toolbar.back.setOnClickListener { findNavController().popBackStack() }
        b.delete.setOnClickListener { model.delete(id) }
        b.edit.setOnClickListener {
            findNavController().navigate(R.id.detail_to_edit, bundleOf("citaId" to id))
        }
        b.delete.isEnabled = false
        b.edit.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    model.repository
                        .observe(id)
                        .catch { model.error.value = "No se pudo cargar la cita." }
                        .collect { cita ->
                            b.loading.isVisible = false
                            if (cita == null) {
                                findNavController().popBackStack(R.id.homeFragment, false)
                                return@collect
                            }
                            b.toolbar.title.text = cita.nombre
                            b.breed.text = FormViewModel.breedLabel(cita.raza)
                            b.symptom.text = cita.sintoma
                            b.owner.text = cita.propietario
                            b.phone.text = cita.telefono
                            b.turn.text = getString(R.string.turn, cita.id)
                            b.photo.load(cita.imagenUrl) {
                                crossfade(true)
                                placeholder(R.drawable.dog_head)
                                error(R.drawable.dog_head)
                            }
                            b.delete.isEnabled = !model.deleting.value
                            b.edit.isEnabled = !model.deleting.value
                        }
                }
                launch {
                    model.deleting.collect {
                        b.loading.isVisible = it
                        b.delete.isEnabled = !it
                        b.edit.isEnabled = !it
                    }
                }
                launch {
                    model.deleted.collect {
                        if (it && findNavController().currentDestination?.id == R.id.detailFragment)
                            findNavController().popBackStack(R.id.homeFragment, false)
                    }
                }
                launch {
                    model.error.collect {
                        it?.let { message ->
                            b.loading.isVisible = false
                            Snackbar.make(view, message, Snackbar.LENGTH_LONG).show()
                            model.error.value = null
                        }
                    }
                }
            }
        }
    }
}
