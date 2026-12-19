package com.example.capstone.ui.screens

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.capstone.R
import com.example.capstone.database.FirebaseManager
import com.example.capstone.model.MoodEntry
import com.example.capstone.ui.navigation.BottomNavigationBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogMoodScreen(navController: NavController) {
    var selectedMood by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "LOG MOOD",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background
                )
            )
        },
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MoodIcon("happy", R.drawable.ic_mood_happy, selectedMood) { selectedMood = it }
                    MoodIcon("calm", R.drawable.ic_mood_calm, selectedMood) { selectedMood = it }
                    MoodIcon("sad", R.drawable.ic_mood_sad, selectedMood) { selectedMood = it }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MoodIcon("anxious", R.drawable.ic_mood_anxious, selectedMood) { selectedMood = it }
                    MoodIcon("angry", R.drawable.ic_mood_angry, selectedMood) { selectedMood = it }
                    MoodIcon("excited", R.drawable.ic_mood_excited, selectedMood) { selectedMood = it }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("Optional note", color = colorScheme.onSurface.copy(alpha = 0.6f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = colorScheme.primary.copy(alpha = 0.3f),
                    focusedBorderColor = colorScheme.primary,
                    cursorColor = colorScheme.primary,
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (selectedMood != null) {
                        val entry = MoodEntry(
                            mood = selectedMood!!,
                            note = note
                        )
                        FirebaseManager.saveMood(
                            entry,
                            onSuccess = {
                                Toast.makeText(context, "Mood saved!", Toast.LENGTH_SHORT).show()
                                navController.navigate("garden") {
                                    popUpTo("log") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onFailure = {
                                Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        Toast.makeText(context, "Please select a mood.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .width(260.dp)
                    .height(60.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.secondary,
                    contentColor = colorScheme.onSecondary
                )
            ) {
                Text("Submit Mood", style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

@Composable
fun MoodIcon(
    mood: String,
    @DrawableRes iconRes: Int,
    selectedMood: String?,
    onSelect: (String) -> Unit
) {
    val isSelected = selectedMood == mood
    val colorScheme = MaterialTheme.colorScheme
    val background = colorScheme.surface
    val borderColor = if (isSelected) colorScheme.primary else Color.Transparent

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(110.dp)
            .clip(CircleShape)
            .background(background)
            .border(2.dp, borderColor, CircleShape)
            .clickable { onSelect(mood) }
            .padding(14.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = mood,
            tint = Color.Unspecified,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = mood.replaceFirstChar { it.uppercase() },
            fontSize = 14.sp,
            color = colorScheme.onBackground
        )
    }
}
