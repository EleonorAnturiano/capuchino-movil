package com.scesi.horarios.data.repository

import com.scesi.horarios.domain.SelectedGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Almacena el horario armado en memoria. La persistencia con Room
// se agrega en el hito de persistencia local.
class ScheduleRepository {

    private val selected = MutableStateFlow<List<SelectedGroup>>(emptyList())

    fun getSelectedGroups(): Flow<List<SelectedGroup>> = selected.asStateFlow()

    suspend fun addSelectedGroup(selectedGroup: SelectedGroup) {
        // Reemplaza cualquier grupo previo de la misma materia
        val filtered = selected.value.filterNot {
            it.careerCode == selectedGroup.careerCode &&
                it.subjectCode == selectedGroup.subjectCode
        }
        selected.value = filtered + selectedGroup
    }

    suspend fun removeSelectedGroup(selectedGroup: SelectedGroup) {
        selected.value = selected.value.filterNot {
            it.careerCode == selectedGroup.careerCode &&
                it.subjectCode == selectedGroup.subjectCode &&
                it.groupCode == selectedGroup.groupCode
        }
    }

    suspend fun clearSchedule() {
        selected.value = emptyList()
    }
}
