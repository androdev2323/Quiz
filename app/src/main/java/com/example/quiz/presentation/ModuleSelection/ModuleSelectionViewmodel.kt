package com.example.quiz.presentation.ModuleSelection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quiz.domain.Model.QuizModule
import com.example.quiz.domain.repository.ModuleRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ModuleSelectionViewmodel @Inject constructor(
    private val moduleRepo: ModuleRepo
) : ViewModel() {

    val modules: StateFlow<List<QuizModule>> = moduleRepo.getModules()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            moduleRepo.refreshModules()
        }
    }
}
