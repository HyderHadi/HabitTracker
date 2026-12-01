package xyz.hyderhadi.shedlha.ui.habits.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun ListGuide(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
        )
        Text(
            modifier = Modifier.padding(8.dp),
            text = "Choose a habit to see its history and change its schedule.",
            style = AppTypography.bodyMedium,
            color = Color.Gray
        )
    }
}