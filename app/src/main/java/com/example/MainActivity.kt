package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.EducAfricaRepository
import com.example.ui.EducAfricaApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.EducAfricaViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = EducAfricaRepository(database)

        // Instantiate ViewModel with custom Factory
        val viewModel: EducAfricaViewModel by viewModels {
            EducAfricaViewModelFactory(application, repository)
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EducAfricaApp(viewModel = viewModel)
                }
            }
        }
    }
}

class EducAfricaViewModelFactory(
    private val application: Application,
    private val repository: EducAfricaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EducAfricaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EducAfricaViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
