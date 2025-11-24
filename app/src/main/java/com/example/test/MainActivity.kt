package com.example.test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment // Corrected import
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    private val viewModel: MoodViewModel by viewModels {
        MoodViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoodTrackerTheme {
                val navController = rememberNavController()
                MoodApp(navController = navController, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MoodApp(navController: NavHostController, viewModel: MoodViewModel) {
    NavHost(navController = navController, startDestination = "mood_history") {
        composable("mood_history") {
            MoodTrackerScreen(
                viewModel = viewModel,
                onNavigateToDetail = { entryId ->
                    navController.navigate("mood_detail/$entryId")
                },
                onNavigateToReport = {
                    navController.navigate("weekly_report")
                }
            )
        }
        composable(
            route = "mood_detail/{moodEntryId}",
            arguments = listOf(navArgument("moodEntryId") { type = NavType.IntType })
        ) { backStackEntry ->
            val moodEntryId = backStackEntry.arguments?.getInt("moodEntryId") ?: 0
            MoodDetailScreen(
                viewModel = viewModel,
                moodEntryId = moodEntryId,
                onNavigateUp = { navController.popBackStack() }
            )
        }
        composable("weekly_report") {
            WeeklyReportScreen(
                viewModel = viewModel,
                onNavigateUp = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun getMoodVisuals(mood: String): Pair<String, Color> {
    return when (mood) {
        "Happy" -> "😊" to Color(0xFF4CAF50)
        "Sad" -> "😢" to Color(0xFF2196F3)
        "Angry" -> "😠" to Color(0xFFF44336)
        "Calm" -> "😌" to Color(0xFF00BCD4)
        "Excited" -> "🎉" to Color(0xFFFFC107)
        else -> "😐" to Color.Gray
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodTrackerScreen(
    viewModel: MoodViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToReport: () -> Unit
) {
    val moodEntries by viewModel.moodEntries.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Mood Tracker") },
                actions = {
                    IconButton(onClick = onNavigateToReport) {
                        Icon(Icons.Default.Assessment, contentDescription = "Weekly Report") // Corrected usage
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
        ) {
            Text(
                text = "How are you feeling?",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            MoodSelector(
                moods = viewModel.availableMoods,
                onMoodSelected = { mood -> viewModel.addMoodEntry(mood) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Mood History",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            MoodHistory(
                moodEntries = moodEntries,
                onDeleteEntry = { entry -> viewModel.deleteMoodEntry(entry) },
                onEntryClick = onNavigateToDetail
            )
        }
    }
}

@Composable
fun MoodSelector(
    moods: List<String>,
    onMoodSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        moods.forEach { mood ->
            val (emoji, color) = getMoodVisuals(mood)
            Card(
                onClick = { onMoodSelected(mood) },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = color)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = emoji, fontSize = 40.sp, textAlign = TextAlign.Center)
                    Text(text = mood, fontSize = 14.sp, textAlign = TextAlign.Center, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MoodHistory(
    moodEntries: List<MoodEntry>,
    onDeleteEntry: (MoodEntry) -> Unit,
    onEntryClick: (Int) -> Unit
) {
    if (moodEntries.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No moods logged yet. How are you feeling today?",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(moodEntries, key = { it.id }) { entry ->
                MoodEntryCard(
                    entry = entry,
                    onDelete = { onDeleteEntry(entry) },
                    onClick = { onEntryClick(entry.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodEntryCard(
    entry: MoodEntry,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val (emoji, color) = getMoodVisuals(entry.mood)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(text = emoji, fontSize = 24.sp, modifier = Modifier.padding(end = 12.dp))
                Column {
                    Text(text = entry.mood, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    Text(text = entry.timestamp, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun MoodTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(),
        content = content
    )
}