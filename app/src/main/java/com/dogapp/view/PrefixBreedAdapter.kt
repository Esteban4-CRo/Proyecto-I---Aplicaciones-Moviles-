package com.dogapp.view

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter

/** Whole-label prefix matching, instead of ArrayAdapter's match-any-word behavior. */
class PrefixBreedAdapter(context: Context, private val all: List<String>) :
    ArrayAdapter<String>(context, android.R.layout.simple_dropdown_item_1line, mutableListOf()) {
    private val prefixFilter =
        object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint?.toString()?.trim().orEmpty()
                val result =
                    if (query.length < 2) emptyList()
                    else all.filter { it.startsWith(query, ignoreCase = true) }
                return FilterResults().apply {
                    values = result
                    count = result.size
                }
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults) {
                clear()
                addAll(results.values as List<String>)
                notifyDataSetChanged()
            }
        }

    override fun getFilter() = prefixFilter
}
