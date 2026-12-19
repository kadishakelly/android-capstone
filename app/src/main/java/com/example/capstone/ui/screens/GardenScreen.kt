package com.example.capstone.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.capstone.R
import com.example.capstone.database.FirebaseManager
import com.example.capstone.ui.navigation.BottomNavigationBar
import com.example.capstone.ui.theme.CapstoneTheme
import java.util.Calendar

@Composable
fun GardenScreen(navController: NavHostController) {
    val context = LocalContext.current
    val moodCounts = remember { mutableStateMapOf<String, Int>() }
    val isLoading = remember { mutableStateOf(true) }
    val selectedMoodInfo = remember { mutableStateOf<Pair<String, Int>?>(null) }

    val isNight = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) !in 6..17
    val backgroundImage = if (isNight) R.drawable.night_sky else R.drawable.sunny_sky

    LaunchedEffect(true) {
        FirebaseManager.fetchMoodCounts(
            onResult = {
                moodCounts.putAll(it)
                isLoading.value = false
            },
            onError = {
                Toast.makeText(context, "Error loading garden: ${it.message}", Toast.LENGTH_SHORT)
                    .show()
            }
        )
    }

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = navController) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Background sky image
            Image(
                painter = painterResource(id = backgroundImage),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                if (isLoading.value) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Loading garden...", color = MaterialTheme.colorScheme.onBackground)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 32.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Spacer to visually push plants closer to the bottom (adjust as needed)
                        Spacer(modifier = Modifier.height(120.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            userScrollEnabled = false
                        ) {
                            val allMoods =
                                listOf("happy", "calm", "sad", "anxious", "angry", "excited")

                            items(allMoods.size) { index ->
                                val mood = allMoods[index]
                                val count = moodCounts[mood] ?: 0

                                Box(
                                    modifier = Modifier
                                        .padding(top = 40.dp)
                                        .clickable {
                                            selectedMoodInfo.value = mood to count
                                        },
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    if (count > 0) {
                                        val flowerRes = getFlowerForMood(mood, count)
                                        PlantPotWithFlower(
                                            flowerRes = flowerRes,
                                            potRes = R.drawable.ic_plant_pot
                                        )
                                    } else {
                                        OnlyPlantPot(potRes = R.drawable.ic_plant_pot)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Mood label and log count
                        selectedMoodInfo.value?.let { (mood, count) ->
                            Text(
                                text = "${mood.replaceFirstChar { it.uppercase() }} ($count log${if (count != 1) "s" else ""})",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlantPotWithFlower(flowerRes: Int, potRes: Int) {
    Box(
        modifier = Modifier.size(100.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Image(
            painter = painterResource(id = flowerRes),
            contentDescription = "Flower",
            modifier = Modifier
                .size(60.dp)
                .offset(y = (-80).dp)
        )

        Image(
            painter = painterResource(id = potRes),
            contentDescription = "Plant pot",
            modifier = Modifier.size(100.dp)
        )
    }
}

@Composable
fun OnlyPlantPot(potRes: Int) {
    Box(
        modifier = Modifier.size(100.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Image(
            painter = painterResource(id = potRes),
            contentDescription = "Empty plant pot",
            modifier = Modifier.size(100.dp)
        )
    }
}

fun getFlowerForMood(mood: String, count: Int): Int {
    return when {
        count <= 2 -> when (mood) {
            "happy" -> R.drawable.ic_plant_happy_stage_1
            "calm" -> R.drawable.ic_plant_calm_stage_1
            "sad" -> R.drawable.ic_plant_sad_stage_1
            "anxious" -> R.drawable.ic_plant_anxious_stage_1
            "angry" -> R.drawable.ic_plant_angry_stage_1
            "excited" -> R.drawable.ic_plant_excited_stage_1
            else -> R.drawable.ic_flower_blue
        }

        count in 3..4 -> when (mood) {
            "happy" -> R.drawable.ic_plant_happy_stage_2
            "calm" -> R.drawable.ic_plant_calm_stage_2
            "sad" -> R.drawable.ic_plant_sad_stage_2
            "anxious" -> R.drawable.ic_plant_anxious_stage_2
            "angry" -> R.drawable.ic_plant_angry_stage_2
            "excited" -> R.drawable.ic_plant_excited_stage_2
            else -> R.drawable.ic_flower_blue
        }

        else -> when (mood) {
            "happy" -> R.drawable.ic_plant_happy_stage_3
            "calm" -> R.drawable.ic_plant_calm_stage_3
            "sad" -> R.drawable.ic_plant_sad_stage_3
            "anxious" -> R.drawable.ic_plant_anxious_stage_3
            "angry" -> R.drawable.ic_plant_angry_stage_3
            "excited" -> R.drawable.ic_plant_excited_stage_3
            else -> R.drawable.ic_flower_blue
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Preview() {
    CapstoneTheme {
        GardenScreen(navController = rememberNavController())
    }
}