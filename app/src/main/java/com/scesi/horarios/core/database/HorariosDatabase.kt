package com.scesi.horarios.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.scesi.horarios.core.database.dao.CareerDao
import com.scesi.horarios.core.database.dao.SelectedGroupDao
import com.scesi.horarios.core.database.entity.CareerEntity
import com.scesi.horarios.core.database.entity.SelectedGroupEntity

@Database(
    entities = [CareerEntity::class, SelectedGroupEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HorariosDatabase : RoomDatabase() {
    abstract fun careerDao(): CareerDao
    abstract fun selectedGroupDao(): SelectedGroupDao

    companion object {
        @Volatile
        private var INSTANCE: HorariosDatabase? = null

        fun getDatabase(context: Context): HorariosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HorariosDatabase::class.java,
                    "horarios_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
