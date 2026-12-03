package com.dogapp.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.dogapp.R
import com.dogapp.databinding.FragmentDetailBinding
import com.dogapp.viewmodel.CitasViewModel
import com.google.android.material.snackbar.Snackbar

class DetailFragment : Fragment(R.layout.fragment_detail) {
    private val model: CitasViewModel by viewModels { DogViewModelFactory(repository()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = DataBindingUtil.bind<FragmentDetailBinding>(view)!!
        val id = requireArguments().getLong("citaId")
        b.lifecycleOwner = viewLifecycleOwner
        b.isLoading = true
        b.actionsEnabled = false
        b.toolbar.back.setOnClickListener { findNavController().popBackStack() }
        b.onDeleteClick = View.OnClickListener { model.delete(id) }
        b.onEditClick =
            View.OnClickListener {
                findNavController().navigate(R.id.detail_to_edit, bundleOf("citaId" to id))
            }
        model.cita(id).observe(viewLifecycleOwner) { cita ->
            b.isLoading = model.deleting.value == true
            if (cita == null) {
                findNavController().popBackStack(R.id.homeFragment, false)
                return@observe
            }
            b.cita = cita
            b.photo.load(cita.imagenUrl) {
                crossfade(true)
                placeholder(R.drawable.dog_head)
                error(R.drawable.dog_head)
            }
            b.actionsEnabled = model.deleting.value != true
        }
        model.deleting.observe(viewLifecycleOwner) { deleting ->
            b.isLoading = deleting
            b.actionsEnabled = !deleting && b.cita != null
        }
        model.deleted.observe(viewLifecycleOwner) { deleted ->
            if (deleted && findNavController().currentDestination?.id == R.id.detailFragment) {
                findNavController().popBackStack(R.id.homeFragment, false)
            }
        }
        model.error.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                b.isLoading = false
                Snackbar.make(view, message, Snackbar.LENGTH_LONG).show()
                model.clearError()
            }
        }
    }
}
