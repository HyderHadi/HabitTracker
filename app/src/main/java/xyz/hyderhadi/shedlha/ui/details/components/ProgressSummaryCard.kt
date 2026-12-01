package xyz.hyderhadi.shedlha.ui.details.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography


@Composable
fun ProgressSummaryCard(
    modifier: Modifier = Modifier,
    onStreak: Int
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Box(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
                .size(128.dp)
        ) {

            Text(
                text = "Your streak",
                style = AppTypography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(4.dp).align(Alignment.TopStart)
            )

            Text(
                text = "${onStreak}-day streak",
                style = AppTypography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
            Canvas(
                modifier = Modifier
                    .size(width = 256.dp, height = 72.dp)
                    .align(Alignment.BottomCenter)
            ) {
                drawLine(
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2),
                    strokeWidth = 2.dp.toPx(),
                    color = Color.Black
                )
            }
        }
    }
}