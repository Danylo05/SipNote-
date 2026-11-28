package com.example.sipnote.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sipnote.data.local.TastingEntity
import com.example.sipnote.viewmodel.TastingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TastingViewModel,
    onAddClick: () -> Unit,
    onStatsClick: () -> Unit,
    onItemClick: (Int) -> Unit
) {
    val entries by viewModel.allEntries.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SipNote") },
                actions = {
                    IconButton(onClick = onStatsClick) {
                        Icon(Icons.Default.Info, contentDescription = "Stats and Info")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Entry")
            }
        }
    ) { paddingValues ->
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No tastings logged yet. Add one!")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries) { entry ->
                    TastingCard(entry = entry, onClick = { onItemClick(entry.id) })
                }
            }
        }
    }
}

@Composable
fun TastingCard(entry: TastingEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "${entry.beverageName} (${entry.type})", style = MaterialTheme.typography.titleMedium)
            Text(text = "Origin: ${entry.origin}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Rating: ${entry.rating} / 5", style = MaterialTheme.typography.bodyMedium)
            if (entry.tastingNotes.isNotBlank()) {
                Text(text = "Notes: ${entry.tastingNotes}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}