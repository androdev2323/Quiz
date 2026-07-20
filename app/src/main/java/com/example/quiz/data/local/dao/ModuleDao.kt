package com.example.quiz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.quiz.data.local.entity.ModuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ModuleDao {
    @Query("SELECT * FROM modules")
    fun getAllModules(): Flow<List<ModuleEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertModules(modules: List<ModuleEntity>): List<Long>

    @Query("UPDATE modules SET completed = :completed, score = :score, totalQuestions = :totalQuestions WHERE id = :moduleId")
    suspend fun updateModuleProgress(moduleId: String, completed: Boolean, score: Int, totalQuestions: Int): Int
}
