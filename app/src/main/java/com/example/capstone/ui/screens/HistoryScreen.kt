package com.example.capstone.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.capstone.R
import com.example.capstone.database.FirebaseManager
import com.example.capstone.model.MoodEntry
import com.example.capstone.ui.navigation.BottomNavigationBar
import kotlinx.coroutines.launch
import java.time.*
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(navController: NavHostController) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allEntries = remember { mutableStateListOf<MoodEntry>() }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val isLoading = remember { mutableStateOf(true) }

    var recentlyDeletedMood by remember { mutableStateOf<MoodEntry?>(null) }

    LaunchedEffect(true) {
        FirebaseManager.fetchAllMoods(
            onSuccess = { moods ->
                allEntries.clear()
                allEntries.addAll(moods)
                isLoading.value = false
            },
            onFailure = {
                Toast.makeText(context, "Error loading history: ${it.message}", Toast.LENGTH_SHORT).show()
                isLoading.value = false
            }
        )
    }

    val selectedDayEntries by remember(selectedDate, allEntries) {
        derivedStateOf {
            allEntries.filter {
                val entryDate = Instant.ofEpochMilli(it.timestamp)
                    .atZone(ZoneId.systemDefault()).toLocalDate()
                entryDate == selectedDate
            }
        }
    }


    Scaffold(
        containerColor = backgroundColor,
        bottomBar = { BottomNavigationBar(navController = navController) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CalendarSection(
                allEntries = allEntries,
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading.value) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedDayEntries.isEmpty()) {
                        item {
                            Text("No moods logged on this day.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        }
                    } else {
                        items(selectedDayEntries) { mood ->
                            MoodEntryCardWithDelete(
                                entry = mood,
                                onDelete = {
                                    FirebaseManager.deleteMood(
                                        moodId = mood.id,
                                        onSuccess = {
                                            allEntries.remove(mood)
                                            recentlyDeletedMood = mood

                                            scope.launch {
                                                val result = snackbarHostState.showSnackbar(
                                                    message = "Mood deleted",
                                                    actionLabel = "Undo",
                                                    withDismissAction = true,
                                                    duration = SnackbarDuration.Short
                                                )
                                                if (result == SnackbarResult.ActionPerformed) {
                                                    // Re-save to Firebase
                                                    FirebaseManager.saveMood(
                                                        mood,
                                                        onSuccess = {
                                                            allEntries.add(mood)
                                                            Toast.makeText(context, "Mood restored 🌱", Toast.LENGTH_SHORT).show()
                                                        },
                                                        onFailure = {
                                                            Toast.makeText(context, "Failed to restore mood", Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                }
                                            }
                                        },
                                        onFailure = {
                                            Toast.makeText(context, "Failed to delete mood", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoodEntryCardWithDelete(entry: MoodEntry, onDelete: () -> Unit) {
    val moodIcon = when (entry.mood) {
        "happy" -> R.drawable.ic_mood_excited
        "calm" -> R.drawable.ic_mood_calm
        "sad" -> R.drawable.ic_mood_anxious
        "anxious" -> R.drawable.ic_mood_anxious
        "angry" -> R.drawable.ic_mood_angry
        "excited" -> R.drawable.ic_mood_excited
        else -> R.drawable.ic_flower_blue
    }

    val time = Instant.ofEpochMilli(entry.timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("hh:mm a"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = moodIcon),
                    contentDescription = "Mood Icon",
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "${entry.mood.replaceFirstChar { it.uppercase() }} – $time",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (entry.note.isNotBlank()) {
                        Text(
                            entry.note,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Mood",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun CalendarSection(
    allEntries: List<MoodEntry>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    val firstOfMonth = currentMonth.atDay(1)
    val lastOfMonth = currentMonth.atEndOfMonth()
    val firstDayOfWeek = firstOfMonth.dayOfWeek.value % 7

    val days = (1..lastOfMonth.dayOfMonth).map { firstOfMonth.plusDays((it - 1).toLong()) }

    val paddedDays = buildList {
        addAll(List(firstDayOfWeek) { null })
        addAll(days)
        while (size < 42) add(null)
    }
    val weeks = paddedDays.chunked(7)

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                Text("←", fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                Text("→", fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                Text(
                    text = it,
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        weeks.forEach { week ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                week.forEach { day ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                    ) {
                        DayCell(
                            date = day,
                            isSelected = day == selectedDate,
                            hasMood = day != null && allEntries.any {
                                Instant.ofEpochMilli(it.timestamp)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate() == day
                            },
                            onClick = { if (day != null) onDateSelected(day) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(
    date: LocalDate?,
    isSelected: Boolean,
    hasMood: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent
    val textColor = when {
        date == null -> Color.Transparent
        hasMood -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
    }

    Box(
        modifier = Modifier
            .height(48.dp)
            .fillMaxWidth()
            .padding(2.dp)
            .background(bgColor, shape = MaterialTheme.shapes.small)
            .clickable(enabled = date != null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date?.dayOfMonth?.toString() ?: "",
                color = textColor,
                fontSize = 14.sp
            )
            if (hasMood) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .padding(top = 2.dp)
                        .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                )
            }
        }
    }
}

