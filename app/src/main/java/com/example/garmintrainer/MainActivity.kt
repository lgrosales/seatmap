package com.example.garmintrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.garmintrainer.data.health.HealthConnectManager
import com.example.garmintrainer.data.repository.WorkoutRepository
import com.example.garmintrainer.ui.screens.DashboardScreen
import com.example.garmintrainer.viewmodel.DashboardViewModel
import com.example.garmintrainer.viewmodel.DashboardViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModel: DashboardViewModel by viewModels {
        DashboardViewModelFactory(
            WorkoutRepository(HealthConnectManager(this))
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {
                DashboardScreen(viewModel = viewModel)
            }
        }
    }
}
