package xyz.hyderhadi.shedlha.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable


@Serializable
data object HomeScreen

@Serializable
data object HabitsScreen

@Serializable
data object  SettingsScreen

@Serializable
data class HabitDetails(val habitId: Long)

enum class Destinations(
    val route: Any,
    val label: String,
    val icon: ImageVector
) {
    HOMESCREEN(HomeScreen, "Home", Icons.Default.Home),
    HABITSSCREEN(HabitsScreen, "Habits", Icons.Default.Checklist),
    SETTINGSCREEN(SettingsScreen, "Settings", Icons.Default.Settings),
}