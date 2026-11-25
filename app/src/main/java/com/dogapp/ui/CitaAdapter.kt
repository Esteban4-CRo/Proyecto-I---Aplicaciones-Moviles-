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
import com.dogapp.data.local.CitaEntity
import com.dogapp.databinding.ItemCitaBinding

class CitaAdapter(private val onClick: (Long) -> Unit) :
    ListAdapter<CitaEntity, CitaAdapter.Holder>(
        object : DiffUtil.ItemCallback<CitaEntity>() {
            override fun areItemsTheSame(old: CitaEntity, new: CitaEntity) = old.id == new.id

            override fun areContentsTheSame(old: CitaEntity, new: CitaEntity) = old == new
        }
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
                crossfade(true)
                placeholder(R.drawable.dog_head)
                error(R.drawable.dog_head)
                transformations(CircleCropTransformation())
            }
            root.setOnClickListener { onClick(item.id) }
        }
    }
}
