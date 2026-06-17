package com.scesi.horarios.data.repository

import com.scesi.horarios.core.network.HorariosApiService
import com.scesi.horarios.data.mapper.toDomain
import com.scesi.horarios.domain.Career
import com.scesi.horarios.domain.CareerDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Estado de la carga de carreras desde la red (cache en memoria)
sealed class CareersResult {
    object Loading : CareersResult()
    data class Success(val careers: List<Career>) : CareersResult()
    data class Error(val message: String) : CareersResult()
}

class CareerRepository(
    private val apiService: HorariosApiService
) {
    private val careersState = MutableStateFlow<CareersResult>(CareersResult.Loading)

    fun getCareers(): Flow<CareersResult> = careersState.asStateFlow()

    suspend fun refreshCareers() {
        careersState.value = CareersResult.Loading
        try {
            val careers = apiService.getCareers().map { it.toDomain() }
            careersState.value = CareersResult.Success(careers)
        } catch (e: Exception) {
            careersState.value = CareersResult.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun getCareerDetail(code: Int): CareerDetail {
        return apiService.getCareerDetail(code).toDomain()
    }
}
