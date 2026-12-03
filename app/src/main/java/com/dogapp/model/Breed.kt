package com.dogapp.model

data class Breed(val path: String, val label: String) {
    override fun toString() = label
}
