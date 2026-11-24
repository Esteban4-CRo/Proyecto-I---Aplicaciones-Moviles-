package com.dogapp.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.dogapp.R
import com.dogapp.databinding.FragmentHomeBinding
import com.dogapp.viewmodel.CitasViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {
    private val model: CitasViewModel by viewModels { DogViewModelFactory(repository()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentHomeBinding.bind(view)
        val adapter = CitaAdapter { id ->
            findNavController().navigate(R.id.home_to_detail, bundleOf("citaId" to id))
        }
        b.list.layoutManager = LinearLayoutManager(requireContext())
        b.list.adapter = adapter
        b.add.setOnClickListener { findNavController().navigate(R.id.home_to_new) }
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
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    model.citas.collect { list ->
                        b.loading.isVisible = list == null
                        b.empty.isVisible = list?.isEmpty() == true
                        b.count.text =
                            resources.getQuantityString(
                                R.plurals.appointments,
                                list?.size ?: 0,
                                list?.size ?: 0,
                            )
                        adapter.submitList(list ?: emptyList())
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
