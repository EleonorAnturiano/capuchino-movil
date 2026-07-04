package com.scesi.horarios.ui.horarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scesi.horarios.core.util.CollisionDetector
import com.scesi.horarios.data.repository.CareerRepository
import com.scesi.horarios.data.repository.ScheduleRepository
import com.scesi.horarios.domain.Career
import com.scesi.horarios.domain.CareerDetail
import com.scesi.horarios.domain.Group
import com.scesi.horarios.domain.SelectedGroup
import com.scesi.horarios.domain.Slot
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

sealed class HorariosUiState {
    data object Loading : HorariosUiState()
    data class Success(val careers: List<Career>) : HorariosUiState()
    data class Error(val message: String) : HorariosUiState()
    data object Empty : HorariosUiState()
}

class HorariosViewModel(
    private val careerRepository: CareerRepository,
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HorariosUiState>(HorariosUiState.Loading)
    val uiState: StateFlow<HorariosUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _allCareers = MutableStateFlow<List<Career>>(emptyList())

    // Mapa de detalles de carreras cargadas
    private val _careerDetails = MutableStateFlow<Map<Int, CareerDetail>>(emptyMap())

    // Mapa de errores de carga de carreras
    private val _careerErrors = MutableStateFlow<Map<Int, String>>(emptyMap())
    val careerErrors: StateFlow<Map<Int, String>> = _careerErrors.asStateFlow()

    // Grupos seleccionados
    val selectedGroups: StateFlow<List<SelectedGroup>> = scheduleRepository.getSelectedGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mapa de colores asignados a materias (subjectCode -> colorIndex)
    private val _colorMap = MutableStateFlow<Map<Int, Int>>(emptyMap())

    // Colisiones detectadas (subjectCode -> groupCode -> hasCollision)
    private val _collisions = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    init {
        loadCareers()
        observeSelectedGroups()
    }

    private fun loadCareers() {
        viewModelScope.launch {
            try {
                _uiState.value = HorariosUiState.Loading

                // Intentar refrescar desde la API
                try {
                    careerRepository.refreshCareers()
                } catch (e: Exception) {
                    // Si falla, continuar con el caché
                }

                careerRepository.getCareers().collect { careers ->
                    _allCareers.value = careers
                    filterCareers()
                }
            } catch (e: Exception) {
                _uiState.value = HorariosUiState.Error(e.message ?: "Error al cargar carreras")
            }
        }
    }

    private fun filterCareers() {
        val query = _searchQuery.value.lowercase()
        val filtered = if (query.isEmpty()) {
            _allCareers.value
        } else {
            _allCareers.value.filter {
                it.name.lowercase().contains(query) ||
                        it.code.toString().contains(query)
            }
        }

        _uiState.value = if (filtered.isEmpty()) {
            HorariosUiState.Empty
        } else {
            HorariosUiState.Success(filtered)
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        filterCareers()
    }

    fun refreshCareers() {
        loadCareers()
    }

    fun loadCareerDetail(careerCode: Int, careerName: String) {
        viewModelScope.launch {
            try {
                android.util.Log.d("HorariosViewModel", "===== LOADING CAREER DETAIL =====")
                android.util.Log.d("HorariosViewModel", "Career: $careerName")
                android.util.Log.d("HorariosViewModel", "Code: $careerCode")
                android.util.Log.d("HorariosViewModel", "URL: https://capuchino-scesi.web.app/data/FCyT/2026-01/$careerCode.json")

                // Agregar timeout de 30 segundos
                val detail = withTimeout(30000L) {
                    careerRepository.getCareerDetail(careerCode)
                }

                android.util.Log.d("HorariosViewModel", "✓ SUCCESS: Loaded ${detail.levels.size} levels")
                detail.levels.forEachIndexed { index, level ->
                    android.util.Log.d("HorariosViewModel", "  Level ${index + 1}: ${level.code} - ${level.subjects.size} subjects")
                }

                _careerDetails.value = _careerDetails.value + (careerCode to detail)
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                val errorMsg = "La solicitud tardó demasiado. Verifica tu conexión."
                android.util.Log.e("HorariosViewModel", "✗ TIMEOUT: Career detail request timed out after 30s", e)
                _careerErrors.value = _careerErrors.value + (careerCode to errorMsg)
                _careerDetails.value = _careerDetails.value + (careerCode to CareerDetail(
                    code = careerCode,
                    name = careerName,
                    pdfUrl = "",
                    levels = emptyList()
                ))
            } catch (e: java.net.UnknownHostException) {
                val errorMsg = "Sin conexión a internet. Verifica tu red."
                android.util.Log.e("HorariosViewModel", "✗ NETWORK ERROR: Cannot resolve host - Check internet connection", e)
                _careerErrors.value = _careerErrors.value + (careerCode to errorMsg)
                _careerDetails.value = _careerDetails.value + (careerCode to CareerDetail(
                    code = careerCode,
                    name = careerName,
                    pdfUrl = "",
                    levels = emptyList()
                ))
            } catch (e: retrofit2.HttpException) {
                val errorMsg = when (e.code()) {
                    404 -> "No se encontró información para esta carrera (Error 404)"
                    500 -> "Error del servidor. Intenta más tarde."
                    else -> "Error de red (${e.code()}). Intenta nuevamente."
                }
                android.util.Log.e("HorariosViewModel", "✗ HTTP ERROR ${e.code()}: ${e.message()}", e)
                android.util.Log.e("HorariosViewModel", "Response body: ${e.response()?.errorBody()?.string()}")
                _careerErrors.value = _careerErrors.value + (careerCode to errorMsg)
                _careerDetails.value = _careerDetails.value + (careerCode to CareerDetail(
                    code = careerCode,
                    name = careerName,
                    pdfUrl = "",
                    levels = emptyList()
                ))
            } catch (e: kotlinx.serialization.SerializationException) {
                val errorMsg = "Error al procesar los datos. La información puede estar en formato incorrecto."
                android.util.Log.e("HorariosViewModel", "✗ PARSING ERROR: Failed to parse JSON response", e)
                android.util.Log.e("HorariosViewModel", "Error details: ${e.message}")
                e.printStackTrace()
                _careerErrors.value = _careerErrors.value + (careerCode to errorMsg)
                _careerDetails.value = _careerDetails.value + (careerCode to CareerDetail(
                    code = careerCode,
                    name = careerName,
                    pdfUrl = "",
                    levels = emptyList()
                ))
            } catch (e: Exception) {
                val errorMsg = "Error desconocido: ${e.message ?: "No se pudo cargar la información"}"
                android.util.Log.e("HorariosViewModel", "✗ UNKNOWN ERROR: ${e.javaClass.simpleName} - ${e.message}", e)
                e.printStackTrace()
                _careerErrors.value = _careerErrors.value + (careerCode to errorMsg)
                _careerDetails.value = _careerDetails.value + (careerCode to CareerDetail(
                    code = careerCode,
                    name = careerName,
                    pdfUrl = "",
                    levels = emptyList()
                ))
            }
        }
    }

    fun getCareerDetail(careerCode: Int): StateFlow<CareerDetail?> {
        return _careerDetails.map { it[careerCode] }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    }

    fun toggleGroup(
        subjectCode: Int,
        subjectName: String,
        group: Group,
        careerCode: Int,
        careerName: String
    ) {
        viewModelScope.launch {
            val isSelected = isGroupSelected(subjectCode, group.code)

            if (isSelected) {
                // Remover grupo seleccionado
                val selectedGroup = SelectedGroup(
                    careerCode = careerCode,
                    careerName = careerName,
                    subjectCode = subjectCode,
                    subjectName = subjectName,
                    groupCode = group.code,
                    teacher = group.teacher,
                    schedule = group.schedule
                )
                scheduleRepository.removeSelectedGroup(selectedGroup)
                // Liberar color si no hay más grupos de esta materia
                val remainingGroups = selectedGroups.value.filter { it.subjectCode == subjectCode }
                if (remainingGroups.isEmpty()) {
                    _colorMap.value = _colorMap.value - subjectCode
                }
            } else {
                // MEJORA: Solo 1 grupo por materia
                // Primero, remover cualquier grupo previamente seleccionado de esta materia
                val previouslySelected = selectedGroups.value.find { it.subjectCode == subjectCode }
                if (previouslySelected != null) {
                    android.util.Log.d("HorariosViewModel", "Deseleccionando grupo anterior ${previouslySelected.groupCode} de $subjectName")
                    scheduleRepository.removeSelectedGroup(previouslySelected)
                }

                // Ahora agregar el nuevo grupo
                val selectedGroup = SelectedGroup(
                    careerCode = careerCode,
                    careerName = careerName,
                    subjectCode = subjectCode,
                    subjectName = subjectName,
                    groupCode = group.code,
                    teacher = group.teacher,
                    schedule = group.schedule
                )
                scheduleRepository.addSelectedGroup(selectedGroup)

                // Asignar color automáticamente si no tiene
                if (!_colorMap.value.containsKey(subjectCode)) {
                    val usedColors = _colorMap.value.values.toSet()
                    val availableColor = (0..15).firstOrNull { it !in usedColors } ?: (_colorMap.value.size % 16)
                    _colorMap.value = _colorMap.value + (subjectCode to availableColor)
                }
            }

            // Recalcular colisiones
            detectCollisions()
        }
    }

    fun isGroupSelected(subjectCode: Int, groupCode: String): Boolean {
        return selectedGroups.value.any {
            it.subjectCode == subjectCode && it.groupCode == groupCode
        }
    }

    fun getColorForSubject(subjectCode: Int, subjectName: String): Int? {
        return _colorMap.value[subjectCode]
    }

    fun hasCollision(subjectCode: Int, groupCode: String): Boolean {
        val key = "$subjectCode-$groupCode"
        return _collisions.value[key] == true
    }

    // Verifica si un grupo tendría conflicto con las selecciones actuales
    fun wouldGroupCollide(groupSchedule: List<Slot>, excludeSubjectCode: Int? = null): Boolean {
        val currentGroups = selectedGroups.value.filter {
            excludeSubjectCode == null || it.subjectCode != excludeSubjectCode
        }

        for (selectedGroup in currentGroups) {
            if (hasScheduleOverlap(groupSchedule, selectedGroup.schedule)) {
                return true
            }
        }
        return false
    }

    fun clearSchedule() {
        viewModelScope.launch {
            scheduleRepository.clearSchedule()
            _colorMap.value = emptyMap()
            _collisions.value = emptyMap()
        }
    }

    private fun observeSelectedGroups() {
        viewModelScope.launch {
            selectedGroups.collect { groups ->
                detectCollisions()
            }
        }
    }

    private fun detectCollisions() {
        val groups = selectedGroups.value
        val collisionMap = mutableMapOf<String, Boolean>()

        // Detectar colisiones entre todos los grupos
        for (i in groups.indices) {
            for (j in i + 1 until groups.size) {
                val group1 = groups[i]
                val group2 = groups[j]

                // Verificar si hay overlap en los horarios
                val hasOverlap = hasScheduleOverlap(group1.schedule, group2.schedule)

                if (hasOverlap) {
                    val key1 = "${group1.subjectCode}-${group1.groupCode}"
                    val key2 = "${group2.subjectCode}-${group2.groupCode}"
                    collisionMap[key1] = true
                    collisionMap[key2] = true
                }
            }
        }

        _collisions.value = collisionMap
    }

    private fun hasScheduleOverlap(schedule1: List<Slot>, schedule2: List<Slot>): Boolean {
        for (slot1 in schedule1) {
            for (slot2 in schedule2) {
                if (CollisionDetector.slotsOverlap(slot1, slot2)) {
                    return true
                }
            }
        }
        return false
    }
}
