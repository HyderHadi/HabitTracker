package xyz.hyderhadi.shedlha.ui.details.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun HabitSummary(
    habitName: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .padding(24.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = habitName,
            style = AppTypography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}