package com.example.capstone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.compose.rememberNavController
import com.example.capstone.ui.navigation.MainNavigation
import com.example.capstone.ui.theme.CapstoneTheme
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        val isDarkTheme = applyThemeBasedOnTime()

        setContent {
            CapstoneTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                MainNavigation(navController)
            }
        }
    }

    //  Modified to return the theme state
    private fun applyThemeBasedOnTime(): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return if (hour in 6..17) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            false
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            true
        }
    }
}
