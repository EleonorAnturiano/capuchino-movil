package com.scesi.horarios.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.scesi.horarios.core.database.entity.SelectedGroupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SelectedGroupDao {
    @Query("SELECT * FROM selected_groups")
    fun getAllSelectedGroups(): Flow<List<SelectedGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: SelectedGroupEntity)

    @Delete
    suspend fun deleteGroup(group: SelectedGroupEntity)

    @Query("DELETE FROM selected_groups")
    suspend fun deleteAll()

    @Query("SELECT * FROM selected_groups WHERE careerCode = :careerCode AND subjectCode = :subjectCode AND groupCode = :groupCode")
    suspend fun getGroup(careerCode: Int, subjectCode: Int, groupCode: String): SelectedGroupEntity?
}
