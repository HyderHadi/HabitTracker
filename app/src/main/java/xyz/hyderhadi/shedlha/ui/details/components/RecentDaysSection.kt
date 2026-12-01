package xyz.hyderhadi.shedlha.ui.details.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.domain.model.HabitWithCompletionsAndSchedule
import xyz.hyderhadi.shedlha.ui.home.components.currentDay
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RecentDaysSection(
    modifier: Modifier = Modifier,
    completions: List<Long>
) {

    val lastSevenDays = (6L downTo 0L).map {
        currentDay.minusDays(it)
    }



    // formatting a string for the date

    val monthDay = DateTimeFormatter.ofPattern("MMM d")
    val day = DateTimeFormatter.ofPattern("d")

    val dateString = if(lastSevenDays.first().month == lastSevenDays.last().month) {
        "${lastSevenDays.first().format(monthDay)}-${lastSevenDays.last().format(day)}"
    } else {
        "${lastSevenDays.first().format(monthDay)}-${lastSevenDays.last().format(monthDay)}"
    }


    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Last 7 days",
            style = AppTypography.titleMedium
        )
        Text(
            text = dateString,
            style = AppTypography.bodyMedium,
            color = Color.Gray
        )
    }

    // formatters for the specific day(s)
    val formattingHistoryDay = DateTimeFormatter.ofPattern("EEE")
    val formattingHistoryDayDate = DateTimeFormatter.ofPattern("d")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (day in lastSevenDays) {
            HistoryDay(
                day = day.format(formattingHistoryDay),
                dayDate = day.format(formattingHistoryDayDate),
                modifier = Modifier.padding(4.dp),
                isDone = day.dayOfWeek.value.toLong() in completions
            )
        }
    }
}

@Composable
fun HistoryDay(
    modifier: Modifier = Modifier,
    day: String,
    dayDate: String,
    isDone: Boolean
) {

    Column(
        modifier = modifier
            .padding(4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = day,
            modifier = Modifier.padding(vertical = 6.dp),
            style = AppTypography.bodyMedium,
            color = Color.Gray
        )

        CustomCheckBox(
            checked = isDone,
            modifier = Modifier.padding(vertical = 2.dp)
        )

        Text(
            text = dayDate,
            modifier = Modifier.padding(vertical = 6.dp),
            style = AppTypography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun CustomCheckBox(
    modifier: Modifier = Modifier,
    checked: Boolean
) {

    val checkedColor = MaterialTheme.colorScheme.primaryContainer
    val uncheckedColor = MaterialTheme.colorScheme.primaryContainer
    val checkmarkColor = MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = modifier
            .size(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(36.dp)
        ) {
            val stroke = 2.dp.toPx()

            drawCircle(
                color = if(checked) checkedColor else uncheckedColor,
                style = if(checked) Fill else Stroke(stroke)
            )

            if(checked) {

                val path = Path().apply {
                    moveTo(size.width * 0.22f, size.height * 0.52f)
                    lineTo(size.width * 0.42f, size.height * 0.70f)
                    lineTo(size.width * 0.78f, size.height * 0.32f)
                }

                drawPath(
                    path = path,
                    color = checkmarkColor,
                    style = Stroke(
                        width = stroke,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            } else {

                // drawing an X sign if the habit isn't done
                val padding = size.minDimension * 0.25f
                drawLine(
                    color = checkedColor,
                    start = Offset(padding, padding),
                    end = Offset(size.width - padding, size.height - padding),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                drawLine(
                    color = checkedColor,
                    start = Offset(size.width - padding, padding),
                    end = Offset(padding, size.height - padding),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}