package com.example.capstone.ui.screens

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Spa
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.capstone.R


sealed class Screens(
    val route: String,
    val icon: ImageVector,
    @StringRes val label: Int
) {
    object Home : Screens("home", Icons.Filled.Home, R.string.home)
    object Log : Screens("log", Icons.Filled.Edit, R.string.log)
    object Garden : Screens("garden", Icons.Filled.Spa, R.string.garden)
    object History : Screens("history", Icons.Filled.History, R.string.history)
}