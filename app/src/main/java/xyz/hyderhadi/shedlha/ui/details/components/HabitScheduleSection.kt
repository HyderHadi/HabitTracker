package xyz.hyderhadi.shedlha.ui.details.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.habits.components.WeekDays
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun HabitScheduleSection(
    modifier: Modifier = Modifier,
    habitSchedule: List<Int>,
    habitTrigger: String
) {


    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.CalendarMonth,
            contentDescription = null,
            modifier = Modifier.size(32.dp).alpha(0.5f)
        )

        Column(
            modifier = Modifier
                .padding(8.dp)
        ) {
            Text(
                text = """
                    ${if(habitSchedule.size == 7) "Every day" else habitSchedule.joinToString(", ") { WeekDays.fromNumber(it)?.dayName ?: "Unknown" } }
                    """.trimIndent(),
                style = AppTypography.titleMedium
            )
            Text(
                text = habitTrigger,
                style = AppTypography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = Color.Gray
    )
}