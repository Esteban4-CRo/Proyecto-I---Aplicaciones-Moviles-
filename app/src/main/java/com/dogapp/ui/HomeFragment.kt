package com.dogapp.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingUtil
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
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    model.citas.collect { list ->
                        b.isLoading = list == null
                        b.isEmpty = list?.isEmpty() == true
                        b.countText =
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
                            b.isLoading = false
                            Snackbar.make(view, message, Snackbar.LENGTH_LONG).show()
                            model.error.value = null
                        }
                    }
                }
            }
        }
    }
}
