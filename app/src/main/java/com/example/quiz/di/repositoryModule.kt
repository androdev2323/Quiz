package com.example.quiz.di

import com.example.quiz.data.repo.QuestionRepoImpl
import com.example.quiz.domain.repository.QuestionRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun bindQuestionRepo(impl: QuestionRepoImpl): QuestionRepo
}
