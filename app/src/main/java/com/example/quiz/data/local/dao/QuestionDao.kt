package com.example.quiz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.quiz.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE moduleId = :moduleId ORDER BY id ASC")
    fun getQuestionsForModule(moduleId: String): Flow<List<QuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>): List<Long>

    @Query("UPDATE questions SET userSelectedOption = :selectedOption WHERE id = :questionId AND moduleId = :moduleId")
    suspend fun updateAnswer(moduleId: String, questionId: Int, selectedOption: Int?): Int

    @Query("UPDATE questions SET userSelectedOption = null WHERE moduleId = :moduleId")
    suspend fun resetAnswers(moduleId: String): Int
}
