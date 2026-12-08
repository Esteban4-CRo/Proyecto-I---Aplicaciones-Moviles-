package com.dogapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.dogapp.R
import com.dogapp.data.model.Cita
import com.dogapp.databinding.ItemCitaBinding

class CitaAdapter(private val onClick: (String) -> Unit) :
    ListAdapter<Cita, CitaAdapter.Holder>(
        object : DiffUtil.ItemCallback<Cita>() {
            override fun areItemsTheSame(old: Cita, new: Cita) = old.id == new.id

            override fun areContentsTheSame(old: Cita, new: Cita) = old == new
        },
    ) {
    class Holder(val binding: ItemCitaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, type: Int) =
        Holder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_cita,
                parent,
                false,
            )
        )

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        holder.binding.apply {
            cita = item
            executePendingBindings()
            photo.load(item.imagenUrl) {
                crossfade(enable = true)
                placeholder(R.drawable.dog_head)
                error(R.drawable.dog_head)
                transformations(CircleCropTransformation())
            }
            root.setOnClickListener { onClick(item.id) }
        }
    }
}
