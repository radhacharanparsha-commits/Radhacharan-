package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.DailyProgressRepository
import com.example.ui.DailyTrackerViewModel
import com.example.ui.SadhanaCalendarScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup database and repository references for construction
        val database = AppDatabase.getDatabase(this)
        val repository = DailyProgressRepository(database.dailyProgressDao())
        
        // Instantiate the ViewModel using our custom Factory builder
        val viewModel: DailyTrackerViewModel by viewModels {
            DailyTrackerViewModel.Factory(repository)
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SadhanaCalendarScreen(viewModel = viewModel)
                }
            }
        }
    }
}
