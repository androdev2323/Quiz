package com.example.quiz.di

import android.content.Context
import androidx.room.Room
import com.example.quiz.data.local.QuizDatabase
import com.example.quiz.data.local.dao.ModuleDao
import com.example.quiz.data.local.dao.QuestionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideQuizDatabase(
        @ApplicationContext context: Context
    ): QuizDatabase {
        return Room.databaseBuilder(
            context,
            QuizDatabase::class.java,
            "quiz_database"
        ).build()
    }

    @Provides
    fun provideModuleDao(database: QuizDatabase): ModuleDao {
        return database.moduleDao()
    }

    @Provides
    fun provideQuestionDao(database: QuizDatabase): QuestionDao {
        return database.questionDao()
    }
}
