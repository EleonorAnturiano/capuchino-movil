package com.scesi.horarios.ui.buscador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scesi.horarios.data.repository.CareerRepository

class BuscadorViewModelFactory(
    private val repository: CareerRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BuscadorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BuscadorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
