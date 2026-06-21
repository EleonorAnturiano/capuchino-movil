package com.scesi.horarios.ui.detallecarrera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scesi.horarios.data.repository.CareerRepository
import com.scesi.horarios.data.repository.ScheduleRepository

class DetalleCarreraViewModelFactory(
    private val savedStateHandle: SavedStateHandle,
    private val careerRepository: CareerRepository,
    private val scheduleRepository: ScheduleRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetalleCarreraViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetalleCarreraViewModel(savedStateHandle, careerRepository, scheduleRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
