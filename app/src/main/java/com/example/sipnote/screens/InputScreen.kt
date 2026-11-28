package com.example.sipnote.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sipnote.data.local.TastingEntity
import com.example.sipnote.viewmodel.TastingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    viewModel: TastingViewModel,
    entryId: Int?,
    onNavigateBack: () -> Unit
) {
    // Form State
    var beverageName by rememberSaveable { mutableStateOf("") }
    var origin by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("Coffee") }
    var tastingNotes by rememberSaveable { mutableStateOf("") }
    var rating by rememberSaveable { mutableStateOf(0) }

    // UI State
    var nameError by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }
    val types = listOf("Coffee", "Tea")

    // Load existing data if in Edit Mode
    val entries by viewModel.allEntries.collectAsState()
    LaunchedEffect(entryId, entries) {
        if (entryId != null) {
            val existingEntry = entries.find { it.id == entryId }
            if (existingEntry != null) {
                beverageName = existingEntry.beverageName
                origin = existingEntry.origin
                type = existingEntry.type
                tastingNotes = existingEntry.tastingNotes
                rating = existingEntry.rating
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (entryId == null) "Add Tasting" else "Edit Tasting") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Beverage Name
            OutlinedTextField(
                value = beverageName,
                onValueChange = {
                    beverageName = it
                    if (it.isNotBlank()) nameError = false
                },
                label = { Text("Beverage Name *") },
                isError = nameError,
                supportingText = { if (nameError) Text("Please enter a name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Origin
            OutlinedTextField(
                value = origin,
                onValueChange = { origin = it },
                label = { Text("Origin") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Type Dropdown
            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = !typeExpanded }
            ) {
                OutlinedTextField(
                    value = type,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    types.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                type = selectionOption
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            // Animated Star Rating Component
            Text("Rating", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            AnimatedStarRating(
                rating = rating,
                onRatingChanged = { rating = it }
            )

            // Tasting Notes
            OutlinedTextField(
                value = tastingNotes,
                onValueChange = { tastingNotes = it },
                label = { Text("Tasting Notes") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )

            Spacer(modifier = Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    if (beverageName.isBlank()) {
                        nameError = true
                    } else {
                        val newEntry = TastingEntity(
                            id = entryId ?: 0,
                            beverageName = beverageName,
                            type = type,
                            origin = origin,
                            tastingNotes = tastingNotes,
                            rating = rating
                        )
                        if (entryId == null) {
                            viewModel.insertEntry(newEntry)
                        } else {
                            viewModel.updateEntry(newEntry)
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(if (entryId == null) "Save" else "Update", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// THE CUSTOM UI FEATURE: Animated Star Rating
@Composable
fun AnimatedStarRating(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    maxRating: Int = 5
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (i in 1..maxRating) {
            val isSelected = i <= rating
            // Bounce animation when star is selected
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.2f else 1.0f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 1000f),
                label = "StarScale"
            )

            Icon(
                imageVector = if (isSelected) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = "Star $i",
                tint = if (isSelected) Color(0xFFFFB300) else Color.Gray,
                modifier = Modifier
                    .size(40.dp)
                    .scale(scale)
                    .clickable { onRatingChanged(i) }
            )
        }
    }
}