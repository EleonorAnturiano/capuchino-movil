package com.scesi.horarios.ui.configuracion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scesi.horarios.core.datastore.PreferencesManager
import com.scesi.horarios.data.repository.CareerRepository

class ConfiguracionViewModelFactory(
    private val preferencesManager: PreferencesManager,
    private val careerRepository: CareerRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ConfiguracionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ConfiguracionViewModel(preferencesManager, careerRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
