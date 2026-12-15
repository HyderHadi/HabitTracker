package xyz.hyderhadi.shedlha.ui.settings.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun Footer(
    appVersion: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Habit Tracker . Version $appVersion",
        style = AppTypography.bodyLarge,
        modifier = modifier.padding(16.dp)
    )
}