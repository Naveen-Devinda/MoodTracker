package com.example.test

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodDetailScreen(
    viewModel: MoodViewModel,
    moodEntryId: Int,
    onNavigateUp: () -> Unit
) {
    viewModel.getEntryById(moodEntryId)
    val entry by viewModel.selectedMoodEntry.collectAsState()

    var currentNote by remember(entry) { mutableStateOf(entry?.note ?: "") }
    var currentMood by remember(entry) { mutableStateOf(entry?.mood ?: "") }
    var isMoodDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Mood Entry") },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        entry?.let { moodEntry ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text("Mood:", style = MaterialTheme.typography.titleMedium)
                
                Box {
                    Text(
                        text = currentMood,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isMoodDropdownExpanded = true }
                            .padding(vertical = 12.dp),
                        fontSize = 24.sp
                    )
                    DropdownMenu(
                        expanded = isMoodDropdownExpanded,
                        onDismissRequest = { isMoodDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        viewModel.availableMoods.forEach { mood ->
                            DropdownMenuItem(
                                text = { Text(mood) },
                                onClick = {
                                    currentMood = mood
                                    isMoodDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Timestamp:", style = MaterialTheme.typography.titleMedium)
                Text(moodEntry.timestamp, modifier = Modifier.padding(vertical = 8.dp))

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = currentNote,
                    onValueChange = { currentNote = it },
                    label = { Text("Add a journal note") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.updateMoodEntry(moodEntry, currentMood, currentNote)
                        onNavigateUp()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Save")
                }
            }
        }
    }
}
