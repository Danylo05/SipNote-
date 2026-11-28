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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sipnote.R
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

    val totalDrinks = entries.size
    val averageRating = if (totalDrinks > 0) {
        entries.sumOf { it.rating }.toFloat() / totalDrinks
    } else {
        0f
    }

    // Use the translated string as the initial state
    var factText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val errorString = stringResource(R.string.fact_error)

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getRandomFact()
            factText = response.text
            isLoading = false
        } catch (e: Exception) {
            factText = errorString
            isLoading = false
            isError = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.stats)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.your_stats), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                    // Pass variables into localized strings
                    Text(stringResource(R.string.total_drinks, totalDrinks), style = MaterialTheme.typography.bodyLarge)

                    if (totalDrinks > 0) {
                        Text(stringResource(R.string.avg_rating, String.format("%.1f", averageRating)), style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Text(stringResource(R.string.avg_rating_na), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.fact_of_the_day), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                        Text(stringResource(R.string.loading), modifier = Modifier.align(Alignment.CenterHorizontally))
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
                                            factText = errorString
                                            isLoading = false
                                            isError = true
                                        }
                                    }
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }
            }
        }
    }
}