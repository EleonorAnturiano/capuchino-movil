package com.scesi.horarios.ui.detallecarrera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scesi.horarios.data.repository.CareerRepository

class DetalleCarreraViewModelFactory(
    private val savedStateHandle: SavedStateHandle,
    private val careerRepository: CareerRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetalleCarreraViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetalleCarreraViewModel(savedStateHandle, careerRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
