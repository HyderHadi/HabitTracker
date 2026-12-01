package xyz.hyderhadi.shedlha.ui.habits.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography


@Composable
fun HabitRow(
    modifier: Modifier = Modifier,
    onDetailsClick:() -> Unit = { },
    name: String,
    trigger: String,
    habitSchedule: List<Long>
) {

    Row(
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable(
                onClick = {
                    onDetailsClick()
                }
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            Text(
                text = name,
                style = AppTypography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
            )
            Text(
                text = """
                    ${if(habitSchedule.size == 7) "Every day" else habitSchedule.joinToString(", ") { WeekDays.fromNumber(it.toInt())?.dayName ?: "Unknown" } } ${if (trigger.isBlank()) "" else ". $trigger"}
                    """.trimIndent(),
                style = AppTypography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
            )
        }


        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = "Details screen"
        )
    }
}


enum class WeekDays(
    val dayNumber: Int,
    val dayName: String
) {
    SUNDAY(dayNumber = 1, dayName = "Sun"),
    MONDAY(dayNumber = 2, dayName = "Mon"),
    TUESDAY(dayNumber = 3, dayName = "Tue"),
    WEDNESDAY(dayNumber = 4, dayName = "Wed"),
    THURSDAY(dayNumber = 5, dayName = "Thu"),
    FRIDAY(dayNumber = 6, dayName = "Fri"),
    SATURDAY(dayNumber = 7, dayName = "Sat");

    companion object {
        fun fromNumber(dayNumber: Int): WeekDays? {
            return entries.find { it.dayNumber == dayNumber }
        }
    }
}