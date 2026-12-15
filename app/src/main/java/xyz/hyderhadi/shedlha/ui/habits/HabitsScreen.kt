package xyz.hyderhadi.shedlha.ui.habits

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import xyz.hyderhadi.shedlha.HabitApp
import xyz.hyderhadi.shedlha.ui.habits.components.AddHabitAlertDialog
import xyz.hyderhadi.shedlha.ui.habits.components.HabitRow
import xyz.hyderhadi.shedlha.ui.habits.components.HabitsScreenHeadline
import xyz.hyderhadi.shedlha.ui.habits.components.HabitsScreenTopBar
import xyz.hyderhadi.shedlha.ui.habits.components.ListGuide
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import xyz.hyderhadi.shedlha.ui.viewModelFactory


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HabitsScreen(
    viewModel: HabitsScreenViewModel = viewModel(factory = viewModelFactory {
        HabitsScreenViewModel(
            repository = HabitApp.appModule.habitRepository,
            settingsRepository = HabitApp.appModule.settingsRepository
        )
    }),
    onDetailsClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HabitsScreen(
        uiState = state,
        onDetailsClick = onDetailsClick,
        onSaveClick = viewModel::upsertHabit
    )
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun HabitsScreen(
    modifier: Modifier = Modifier,
    uiState: HabitsScreenUiState,
    onDetailsClick: (Long) -> Unit,
    onSaveClick: (String, String, List<Int>) -> Unit
) {
    var showAddHabitAlertDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            HabitsScreenTopBar()
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    showAddHabitAlertDialog = true
                },
                text = {
                    Text(
                        text = "Add habit"
                    )
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                modifier = Modifier.padding(bottom = 81.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding),
            verticalArrangement = Arrangement.Center
        ) {
            when(uiState) {
                is HabitsScreenUiState.Success -> {
                    HabitsScreenHeadline(
                        habitCount = uiState.data.size,
                        todayHabitsCount = uiState.todayHabitCount,
                        modifier = Modifier.padding(16.dp)
                    )
                    Text(
                        text = "All habits",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        style = AppTypography.titleMedium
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
                            HabitRow(
                                onDetailsClick = {
                                    onDetailsClick(habit.habit.id)
                                },
                                name = habit.habit.habitName,
                                trigger = habit.habit.habitTrigger,
                                habitSchedule = habit.schedule.map { it.dayOfWeek }
                            )
                        }
                    }
                    ListGuide(
                        modifier = Modifier.weight(0.5f)
                    )
                    if (showAddHabitAlertDialog) {
                        AddHabitAlertDialog(
                            onDismissClick = {
                                showAddHabitAlertDialog = false
                            },
                            onSaveClick = { name, trigger, schedule ->
                                onSaveClick(name, trigger, schedule)
                                showAddHabitAlertDialog = false
                            },
                            isHapticEnabled = uiState.isHapticEnabled
                        )
                    }
                }
                is HabitsScreenUiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                }
                is HabitsScreenUiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = uiState.throwable.message ?: "Something went bad"
                        )
                    }
                }
            }
        }
    }
}