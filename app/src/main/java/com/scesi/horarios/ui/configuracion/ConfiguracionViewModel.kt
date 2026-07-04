package com.scesi.horarios.ui.configuracion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scesi.horarios.core.datastore.PreferencesManager
import com.scesi.horarios.data.repository.CareerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConfiguracionViewModel(
    private val preferencesManager: PreferencesManager,
    private val careerRepository: CareerRepository
) : ViewModel() {

    val theme: StateFlow<String> = preferencesManager.themeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "system"
        )

    fun setTheme(theme: String) {
        viewModelScope.launch {
            preferencesManager.setTheme(theme)
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            careerRepository.clearCache()
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            careerRepository.refreshCareers()
        }
    }
}
