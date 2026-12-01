package xyz.hyderhadi.shedlha.ui.home.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.R
import xyz.hyderhadi.shedlha.domain.model.HabitHomeModel
import xyz.hyderhadi.shedlha.ui.home.HomeScreenUiState
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import xyz.hyderhadi.shedlha.ui.theme.SHEDLHATheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.random.Random

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    uiState: HomeScreenUiState,
    onCheckChange: (Long, Boolean) -> Unit
) {


    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            HomeScreenTopBar()
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            when(uiState) {
                is HomeScreenUiState.Success -> {
                    val progressValue = uiState.data.count { it.isDone }.toFloat() /
                            uiState.data.size.toFloat()
                    val progressLabel = when {
                        uiState.data.isEmpty() -> "Add a habit to get started!"
                        progressValue == 0f -> "Even small steps counts."
                        progressValue < 0.5f -> "Noice, keep the momentum going!"
                        progressValue < 1f -> "You’re acing it. Keep it up!"
                        else -> "Amazing—you completed all your habits today! :)"
                    }
                    DateAndTip(
                        date = currentDay.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                        tipOfTheDay = remember(currentDay) {
                            tipOfTheDayList[Random(currentDay.toEpochDay()).nextInt(tipOfTheDayList.size)]
                        }
                    )
                    DailyProgress(
                        habitDoneCount = uiState.data.count { it.isDone },
                        progress = progressValue,
                        progressLabel = progressLabel,
                        todayHabitTotalCount = uiState.data.size
                    )

                    TodaySectionHeading(
                        countOfTodayHabit = uiState.data.size
                    )
                    LazyColumn(
                        modifier = modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(uiState.data) { habit ->
                            TodayHabitRow(
                                habitHomeModel = habit,
                                onCheckChange = {
                                    onCheckChange(habit.id, habit.isDone)
                                }
                            )
                        }
                    }
                    CompletionGuidance(
                        modifier = Modifier.weight(0.2f)
                    )
                }
                is HomeScreenUiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = uiState.throwable.message ?: "Something went bad"
                        )
                    }
                }
                is HomeScreenUiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                }
            }
        }
    }
}


@Composable
fun HomeScreenTopBar(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .statusBarsPadding()
    ) {
        Text(
            text = stringResource(R.string.home_screen_title),
            style = AppTypography.titleLarge
        )
    }
}

@Composable
fun DateAndTip(
    date: String,
    tipOfTheDay: String
) {

    Text(
        text = date,
        style = AppTypography.bodyMedium,
        color = Color.Gray
    )
    Text(
        text = tipOfTheDay,
        style = AppTypography.headlineMedium
    )
}

@Composable
fun DailyProgress(
    modifier: Modifier = Modifier,
    habitDoneCount: Int,
    progress: Float,
    progressLabel: String,
    todayHabitTotalCount: Int
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.today_progress_label),
                    style = AppTypography.titleMedium
                )
                Text(
                    text = "$habitDoneCount of $todayHabitTotalCount",
                    style = AppTypography.titleMedium,
                    color = MaterialTheme.colorScheme.primaryContainer
                )
            }

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .height(8.dp),
                strokeCap = StrokeCap.Round,
                trackColor = Color.Gray,
                color = MaterialTheme.colorScheme.primaryContainer
            )

            Text(
                text = progressLabel,
                modifier = Modifier
                    .padding(8.dp),
                style = AppTypography.titleSmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun TodaySectionHeading(
    modifier: Modifier = Modifier,
    countOfTodayHabit: Int
) {
    Row(
        modifier = modifier
            .padding(2.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Today's habits",
            style = AppTypography.titleMedium
        )
        Text(
            text = "$countOfTodayHabit scheduled",
            style = AppTypography.titleMedium,
            color = Color.Gray
        )
    }
}


@Composable
fun TodayHabitRow(
    modifier: Modifier = Modifier,
    onCheckChange: (Long) -> Unit,
    habitHomeModel: HabitHomeModel
) {
    Row(
        modifier = modifier
            .padding(4.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = habitHomeModel.habitName,
                style = AppTypography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
            )
            Text(
                text = "${if (habitHomeModel.habitTrigger.isBlank()) "" else "${habitHomeModel.habitTrigger}."} ${if (habitHomeModel.isDone) "Done" else "Not done yet"}",
                style = AppTypography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
            )
        }
        Checkbox(
            checked = habitHomeModel.isDone,
            onCheckedChange = {
                onCheckChange(
                    habitHomeModel.id
                )
            },
            modifier = Modifier,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primaryContainer,
                uncheckedColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
    }
}

@Composable
fun CompletionGuidance(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
        )
        Text(
            text = "Tap a checkbox when you're done. You can always uncheck it.",
            style = AppTypography.bodyMedium,
            color = Color.Gray
        )
    }
}


@RequiresApi(Build.VERSION_CODES.O)
val currentDay: LocalDate = LocalDate.now()

val tipOfTheDayList = listOf(
    "Start small. Keep going.",
    "One habit at a time.",
    "Progress beats perfection.",
    "Brick by brick.",
    "Every step counts.",
    "Always reflect on your progress",
    "50% done better than perfect",
    "Brick by brick."
)

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
private fun DefaultPreview() {
    SHEDLHATheme {
        HomeContent(
            uiState = HomeScreenUiState.Success(
                listOf(
                    HabitHomeModel(
                        id = 1,
                        habitName = "Drink water",
                        habitTrigger = "Im a trigger",
                        isDone = false
                    ),
                    HabitHomeModel(
                        id = 2,
                        habitName = "Drink Tea",
                        habitTrigger = "",
                        isDone = true
                    )
                )
            ),
            onCheckChange = { _, _ ->

            }
        )
    }
}