package com.dogapp.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentFormBinding
import com.dogapp.repository.CitaValidation
import com.dogapp.viewmodel.FormViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

abstract class FormFragment(private val editing: Boolean) : Fragment(R.layout.fragment_form) {
    private val model: FormViewModel by viewModels { DogViewModelFactory(repository()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentFormBinding.bind(view)
        val id = if (editing) requireArguments().getLong("citaId") else 0L
        b.toolbar.title.setText(if (editing) R.string.edit_title else R.string.new_title)
        b.toolbar.back.setOnClickListener { findNavController().popBackStack() }
        b.caption.setText(if (editing) R.string.edit_hint else R.string.form_hint)
        b.save.setText(if (editing) R.string.edit else R.string.save)
        b.save.setIconResource(if (editing) R.drawable.ic_edit else R.drawable.ic_save)
        b.symptomLayout.isVisible = !editing
        b.symptom.setAdapter(
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                CitaValidation.symptoms,
            )
        )
        fun updateButton() {
            b.save.isEnabled =
                model.ready.value &&
                    !model.busy.value &&
                    CitaValidation.required(
                        model.nombre,
                        model.raza,
                        model.propietario,
                        model.telefono,
                    )
        }
        fun fill() {
            b.name.setText(model.nombre)
            b.breed.setText(model.raza, false)
            b.owner.setText(model.propietario)
            b.phone.setText(model.telefono)
            b.symptom.setText(model.sintoma, false)
            updateButton()
        }
        fill()
        b.name.doAfterTextChanged {
            model.nombre = it.toString()
            updateButton()
        }
        b.breed.doAfterTextChanged {
            model.raza = it.toString()
            b.breedLayout.error = null
            updateButton()
        }
        b.owner.doAfterTextChanged {
            model.propietario = it.toString()
            updateButton()
        }
        b.phone.doAfterTextChanged {
            model.telefono = it.toString()
            updateButton()
        }
        b.symptom.setOnItemClickListener { _, _, _, _ -> model.sintoma = b.symptom.text.toString() }
        b.retry.setOnClickListener {
            model.loadBreeds()
            model.initialize(id)
        }
        b.save.setOnClickListener { model.save(id) }
        model.initialize(id)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { model.ready.collect { if (it) fill() } }
                launch {
                    model.breeds.collect { list ->
                        b.breed.setAdapter(
                            PrefixBreedAdapter(requireContext(), list.map { it.label })
                        )
                        b.retry.isVisible = list.isEmpty() && !model.loadingBreeds.value
                    }
                }
                launch {
                    model.loadingBreeds.collect {
                        b.loading.isVisible = it || model.busy.value || model.loadingRecord.value
                        b.retry.isVisible = !it && model.breeds.value.isEmpty()
                    }
                }
                launch {
                    model.loadingRecord.collect {
                        b.loading.isVisible = it || model.busy.value || model.loadingBreeds.value
                    }
                }
                launch {
                    model.busy.collect { busy ->
                        b.loading.isVisible =
                            busy || model.loadingBreeds.value || model.loadingRecord.value
                        listOf(b.name, b.breed, b.owner, b.phone, b.symptom, b.retry).forEach {
                            it.isEnabled = !busy
                        }
                        updateButton()
                    }
                }
                launch {
                    model.error.collect { error ->
                        if (error != null) {
                            Snackbar.make(view, error, Snackbar.LENGTH_LONG).show()
                            if (error.contains("raza válida")) b.breedLayout.error = error
                            model.error.value = null
                        }
                    }
                }
                launch {
                    model.completed.collect {
                        if (it) {
                            model.completed.value = false
                            findNavController().popBackStack(R.id.homeFragment, false)
                        }
                    }
                }
            }
        }
    }
}

class NewFragment : FormFragment(false)

class EditFragment : FormFragment(true)
