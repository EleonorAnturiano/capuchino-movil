package com.scesi.horarios.data.repository

import com.scesi.horarios.core.database.dao.CareerDao
import com.scesi.horarios.core.database.entity.CareerEntity
import com.scesi.horarios.core.network.HorariosApiService
import com.scesi.horarios.data.mapper.toDomain
import com.scesi.horarios.domain.Career
import com.scesi.horarios.domain.CareerDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CareerRepository(
    private val apiService: HorariosApiService,
    private val careerDao: CareerDao
) {
    fun getCareers(): Flow<List<Career>> {
        return careerDao.getAllCareers().map { entities ->
            entities.map { entity ->
                Career(
                    code = entity.code,
                    name = entity.name,
                    pdfUrl = entity.pdfUrl,
                    semester = entity.semester
                )
            }
        }
    }

    suspend fun refreshCareers() {
        try {
            val careers = apiService.getCareers()
            val entities = careers.map { dto ->
                CareerEntity(
                    code = dto.code,
                    name = dto.name,
                    pdfUrl = dto.url,
                    semester = dto.semester
                )
            }
            careerDao.deleteAll()
            careerDao.insertCareers(entities)
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun getCareerDetail(code: Int): CareerDetail {
        return apiService.getCareerDetail(code).toDomain()
    }

    suspend fun clearCache() {
        careerDao.deleteAll()
    }
}
