package com.example.quiz.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.quiz.data.local.dao.ModuleDao
import com.example.quiz.data.local.dao.QuestionDao
import com.example.quiz.data.local.entity.ModuleEntity
import com.example.quiz.data.local.entity.QuestionEntity

@Database(entities = [ModuleEntity::class, QuestionEntity::class], version = 1, exportSchema = false)
@TypeConverters(RoomTypeConverters::class)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun moduleDao(): ModuleDao
    abstract fun questionDao(): QuestionDao
}
