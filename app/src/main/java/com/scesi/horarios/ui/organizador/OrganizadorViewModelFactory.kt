package com.scesi.horarios.ui.organizador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scesi.horarios.data.repository.ScheduleRepository

class OrganizadorViewModelFactory(
    private val repository: ScheduleRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrganizadorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OrganizadorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
