package com.scesi.horarios.ui.detallecarrera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scesi.horarios.core.util.CollisionDetector
import com.scesi.horarios.data.repository.CareerRepository
import com.scesi.horarios.data.repository.ScheduleRepository
import com.scesi.horarios.domain.CareerDetail
import com.scesi.horarios.domain.Group
import com.scesi.horarios.domain.SelectedGroup
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class DetalleCarreraUiState {
    object Loading : DetalleCarreraUiState()
    data class Success(val careerDetail: CareerDetail) : DetalleCarreraUiState()
    data class Error(val message: String) : DetalleCarreraUiState()
}

data class SelectedGroupKey(val subjectCode: Int, val groupCode: String)

class DetalleCarreraViewModel(
    savedStateHandle: SavedStateHandle,
    private val careerRepository: CareerRepository,
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    private val careerCode: Int = savedStateHandle.get<String>("careerCode")?.toInt() ?: 0
    private val careerName: String = savedStateHandle.get<String>("careerName") ?: ""

    private val _uiState = MutableStateFlow<DetalleCarreraUiState>(DetalleCarreraUiState.Loading)
    val uiState: StateFlow<DetalleCarreraUiState> = _uiState.asStateFlow()

    private val _selectedGroups = MutableStateFlow<Map<SelectedGroupKey, Group>>(emptyMap())
    val selectedGroups: StateFlow<Map<SelectedGroupKey, Group>> = _selectedGroups.asStateFlow()

    private val _collisionWarning = MutableStateFlow<String?>(null)
    val collisionWarning: StateFlow<String?> = _collisionWarning.asStateFlow()

    private val existingSchedule = scheduleRepository.getSelectedGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadCareerDetail()
    }

    private fun loadCareerDetail() {
        viewModelScope.launch {
            try {
                _uiState.value = DetalleCarreraUiState.Loading
                val detail = careerRepository.getCareerDetail(careerCode)
                _uiState.value = DetalleCarreraUiState.Success(detail)
            } catch (e: Exception) {
                _uiState.value = DetalleCarreraUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun toggleGroupSelection(subjectCode: Int, subjectName: String, group: Group) {
        val key = SelectedGroupKey(subjectCode, group.code)
        val currentSelected = _selectedGroups.value

        if (currentSelected.containsKey(key)) {
            _selectedGroups.value = currentSelected - key
            _collisionWarning.value = null
        } else {
            val allSchedules = existingSchedule.value.flatMap { it.schedule } +
                    currentSelected.values.flatMap { it.schedule }

            if (CollisionDetector.hasCollision(group.schedule, allSchedules)) {
                _collisionWarning.value = "Colisión detectada con el horario existente"
            } else {
                _collisionWarning.value = null
            }

            _selectedGroups.value = currentSelected + (key to group)
        }
    }

    fun isGroupSelected(subjectCode: Int, groupCode: String): Boolean {
        val key = SelectedGroupKey(subjectCode, groupCode)
        return _selectedGroups.value.containsKey(key)
    }

    fun saveToSchedule() {
        viewModelScope.launch {
            _selectedGroups.value.forEach { (key, group) ->
                val detail = (_uiState.value as? DetalleCarreraUiState.Success)?.careerDetail
                val subject = detail?.levels?.flatMap { it.subjects }?.find { it.code == key.subjectCode }

                if (subject != null) {
                    val selectedGroup = SelectedGroup(
                        careerCode = careerCode,
                        careerName = careerName,
                        subjectCode = subject.code,
                        subjectName = subject.name,
                        groupCode = group.code,
                        teacher = group.teacher,
                        schedule = group.schedule
                    )
                    scheduleRepository.addSelectedGroup(selectedGroup)
                }
            }
            _selectedGroups.value = emptyMap()
        }
    }

    fun getPdfUrl(): String {
        return when (val state = _uiState.value) {
            is DetalleCarreraUiState.Success -> state.careerDetail.pdfUrl
            else -> ""
        }
    }
}
