package com.dogapp.view

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentFormBinding
import com.dogapp.viewmodel.FormViewModel
import com.google.android.material.snackbar.Snackbar

abstract class FormFragment(private val editing: Boolean) : Fragment(R.layout.fragment_form) {
    private val model: FormViewModel by viewModels { DogViewModelFactory(repository()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = DataBindingUtil.bind<FragmentFormBinding>(view)!!
        val id = if (editing) requireArguments().getLong("citaId") else 0L
        b.lifecycleOwner = viewLifecycleOwner
        b.viewModel = model
        b.editing = editing
        b.citaId = id
        b.toolbar.back.setOnClickListener { findNavController().popBackStack() }
        b.save.setIconResource(if (editing) R.drawable.ic_edit else R.drawable.ic_save)
        b.symptom.setAdapter(
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                model.symptoms,
            )
        )
        fun fillNonTwoWay() {
            b.breed.setText(model.raza, false)
            b.symptom.setText(model.sintoma, false)
        }
        fillNonTwoWay()
        b.breed.doAfterTextChanged {
            model.raza = it.toString()
            b.breedLayout.error = null
        }
        b.symptom.setOnItemClickListener { _, _, _, _ -> model.sintoma = b.symptom.text.toString() }
        model.initialize(id)
        model.ready.observe(viewLifecycleOwner) { ready -> if (ready) fillNonTwoWay() }
        model.breeds.observe(viewLifecycleOwner) { list ->
            b.breed.setAdapter(PrefixBreedAdapter(requireContext(), list.map { it.label }))
        }
        model.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Snackbar.make(view, error, Snackbar.LENGTH_LONG).show()
                if (error.contains("raza válida")) b.breedLayout.error = error
                model.clearError()
            }
        }
        model.completed.observe(viewLifecycleOwner) { completed ->
            if (completed) {
                model.clearCompleted()
                findNavController().popBackStack(R.id.homeFragment, false)
            }
        }
    }
}
