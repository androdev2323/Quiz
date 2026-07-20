package com.example.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.quiz.navigation.QuizNavHost
import com.example.quiz.ui.theme.QuizTheme
import androidx.activity.viewModels
import com.example.quiz.presentation.ModuleSelection.ModuleSelectionViewmodel
import com.example.quiz.presentation.QuizScreen.QuizScreenViewmodel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val moduleSelectionViewModel: ModuleSelectionViewmodel by viewModels()
    private val quizViewModel: QuizScreenViewmodel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    QuizNavHost(
                        navController = navController,
                        moduleSelectionViewModel = moduleSelectionViewModel,
                        quizViewModel = quizViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}