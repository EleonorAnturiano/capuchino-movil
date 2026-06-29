package com.scesi.horarios.ui.buscador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scesi.horarios.data.repository.CareerRepository
import com.scesi.horarios.domain.Career
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class BuscadorUiState {
    object Loading : BuscadorUiState()
    data class Success(val careers: List<Career>) : BuscadorUiState()
    object Empty : BuscadorUiState()
    data class Error(val message: String) : BuscadorUiState()
}

@OptIn(FlowPreview::class)
class BuscadorViewModel(
    private val repository: CareerRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<BuscadorUiState> = combine(
        repository.getCareers(),
        _searchQuery.debounce(300)
    ) { careers, query ->
        if (careers.isEmpty()) {
            BuscadorUiState.Empty
        } else {
            val filtered = if (query.isBlank()) {
                careers
            } else {
                careers.filter { it.name.contains(query, ignoreCase = true) }
            }
            if (filtered.isEmpty()) {
                BuscadorUiState.Empty
            } else {
                BuscadorUiState.Success(filtered)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BuscadorUiState.Loading
    )

    init {
        refreshCareers()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refreshCareers() {
        viewModelScope.launch {
            try {
                repository.refreshCareers()
            } catch (e: Exception) {
                // Silently fail, cached data will be shown
            }
        }
    }
}
