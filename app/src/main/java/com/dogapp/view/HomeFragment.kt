package com.dogapp.view

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.dogapp.R
import com.dogapp.databinding.FragmentHomeBinding
import com.dogapp.viewmodel.CitasViewModel
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment(R.layout.fragment_home) {
    private val model: CitasViewModel by viewModels { DogViewModelFactory(repository()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = DataBindingUtil.bind<FragmentHomeBinding>(view)!!
        b.lifecycleOwner = viewLifecycleOwner
        b.isLoading = true
        b.isEmpty = false
        b.onAddClick = View.OnClickListener { findNavController().navigate(R.id.home_to_new) }
        val adapter = CitaAdapter { id ->
            findNavController().navigate(R.id.home_to_detail, bundleOf("citaId" to id))
        }
        b.list.layoutManager = LinearLayoutManager(requireContext())
        b.list.adapter = adapter
        requireActivity()
            .onBackPressedDispatcher
            .addCallback(
                viewLifecycleOwner,
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        requireActivity().moveTaskToBack(true)
                    }
                },
            )
        model.citas.observe(viewLifecycleOwner) { list ->
            b.isLoading = false
            b.isEmpty = list.isEmpty()
            b.countText =
                resources.getQuantityString(R.plurals.appointments, list.size, list.size)
            adapter.submitList(list)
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
