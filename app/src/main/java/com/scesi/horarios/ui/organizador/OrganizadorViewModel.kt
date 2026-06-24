package com.scesi.horarios.ui.organizador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scesi.horarios.data.repository.ScheduleRepository
import com.scesi.horarios.domain.SelectedGroup
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrganizadorViewModel(
    private val repository: ScheduleRepository
) : ViewModel() {

    val selectedGroups: StateFlow<List<SelectedGroup>> = repository.getSelectedGroups()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun removeGroup(group: SelectedGroup) {
        viewModelScope.launch {
            repository.removeSelectedGroup(group)
        }
    }

    fun clearSchedule() {
        viewModelScope.launch {
            repository.clearSchedule()
        }
    }
}
