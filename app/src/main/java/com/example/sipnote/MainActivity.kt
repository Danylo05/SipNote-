package com.example.sipnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sipnote.data.local.AppDatabase
import com.example.sipnote.data.repository.TastingRepository
import com.example.sipnote.screens.HomeScreen
import com.example.sipnote.screens.InputScreen
import com.example.sipnote.screens.StatsScreen
import com.example.sipnote.ui.theme.SipNoteTheme
import com.example.sipnote.viewmodel.TastingViewModel
import com.example.sipnote.viewmodel.TastingViewModel.TastingViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SipNoteTheme {
                val database = AppDatabase.getDatabase(applicationContext)
                val repository = TastingRepository(database.tastingDao())
                val viewModel: TastingViewModel = viewModel(
                    factory = TastingViewModelFactory(repository)
                )

                SipNoteApp(viewModel)
            }
        }
    }
}

@Composable
fun SipNoteApp(viewModel: TastingViewModel) {
    val navController = rememberNavController()

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onAddClick = { navController.navigate("input") },
                    onStatsClick = { navController.navigate("stats") },
                    onItemClick = { entryId ->
                        navController.navigate("input?entryId=$entryId")
                    }
                )
            }
            composable("input?entryId={entryId}") { backStackEntry ->
                val entryId = backStackEntry.arguments?.getString("entryId")?.toIntOrNull()
                InputScreen(
                    viewModel = viewModel,
                    entryId = entryId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("stats") {
                StatsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}