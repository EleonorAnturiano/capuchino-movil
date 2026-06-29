package com.scesi.horarios.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.scesi.horarios.core.database.entity.CareerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CareerDao {
    @Query("SELECT * FROM careers")
    fun getAllCareers(): Flow<List<CareerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareers(careers: List<CareerEntity>)

    @Query("DELETE FROM careers")
    suspend fun deleteAll()
}
