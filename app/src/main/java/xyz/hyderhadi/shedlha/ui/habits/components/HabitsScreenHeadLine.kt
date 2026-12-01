package xyz.hyderhadi.shedlha.ui.habits.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import xyz.hyderhadi.shedlha.ui.home.components.currentDay
import xyz.hyderhadi.shedlha.ui.home.components.tipOfTheDayList
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import kotlin.random.Random


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HabitsScreenHeadline(
    modifier: Modifier = Modifier,
    habitCount: Int,
    todayHabitsCount: Int
) {
    Column(
        modifier = modifier
    ) {
        Text(
            text = remember(currentDay) {
                tipOfTheDayList[Random(currentDay.toEpochDay()).nextInt(tipOfTheDayList.size - 1)]
            },
            style = AppTypography.headlineMedium
        )
        Text(
            text = "$habitCount habits . $todayHabitsCount scheduled today",
            style = AppTypography.bodyMedium,
            color = Color.Gray
        )
    }
}