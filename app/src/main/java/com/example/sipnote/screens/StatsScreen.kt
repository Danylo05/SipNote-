package com.example.sipnote.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sipnote.network.RetrofitClient
import com.example.sipnote.viewmodel.TastingViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: TastingViewModel,
    onNavigateBack: () -> Unit
) {
    val entries by viewModel.allEntries.collectAsState()

    // Calculate Stats
    val totalDrinks = entries.size
    val averageRating = if (totalDrinks > 0) {
        entries.sumOf { it.rating }.toFloat() / totalDrinks
    } else {
        0f
    }

    // Network API State
    var factText by remember { mutableStateOf("Loading fact of the day...") }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Fetch the fact when the screen opens
    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getRandomFact()
            factText = response.text
            isLoading = false
        } catch (e: Exception) {
            factText = "Could not load fact. Check your internet connection."
            isLoading = false
            isError = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stats & Info") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Stats Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Your Stats", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Total Drinks Logged: $totalDrinks", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = if (totalDrinks > 0) "Average Rating: ${String.format("%.1f", averageRating)} / 5" else "Average Rating: N/A",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Fact of the Day Section (Network API)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Fact of the Day", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        Text(
                            text = factText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (isError) {
                            Button(
                                onClick = {
                                    isLoading = true
                                    isError = false
                                    coroutineScope.launch {
                                        try {
                                            val response = RetrofitClient.apiService.getRandomFact()
                                            factText = response.text
                                            isLoading = false
                                        } catch (e: Exception) {
                                            factText = "Could not load fact. Check your internet connection."
                                            isLoading = false
                                            isError = true
                                        }
                                    }
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }
    }
}