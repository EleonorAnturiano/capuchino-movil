package com.scesi.horarios.core.network

import com.scesi.horarios.data.dto.CareerDetailDto
import com.scesi.horarios.data.dto.CareerDto
import retrofit2.http.GET
import retrofit2.http.Path

interface HorariosApiService {
    @GET("data/FCyT/index.json")
    suspend fun getCareers(): List<CareerDto>

    @GET("data/FCyT/2026-01/{code}.json")
    suspend fun getCareerDetail(@Path("code") code: Int): CareerDetailDto
}
