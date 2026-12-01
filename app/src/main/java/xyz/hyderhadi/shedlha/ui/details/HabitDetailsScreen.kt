package xyz.hyderhadi.shedlha.ui.details

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import xyz.hyderhadi.shedlha.HabitApp
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.domain.model.HabitDetailsModel
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity
import xyz.hyderhadi.shedlha.domain.model.HabitWithSchedule
import xyz.hyderhadi.shedlha.ui.details.components.HabitDeleteDialog
import xyz.hyderhadi.shedlha.ui.details.components.HabitDetailsTopBar
import xyz.hyderhadi.shedlha.ui.details.components.HabitEditDialog
import xyz.hyderhadi.shedlha.ui.details.components.HabitScheduleSection
import xyz.hyderhadi.shedlha.ui.details.components.HabitSummary
import xyz.hyderhadi.shedlha.ui.details.components.MarkAsDoneButton
import xyz.hyderhadi.shedlha.ui.details.components.ProgressSummaryCard
import xyz.hyderhadi.shedlha.ui.details.components.RecentDaysSection
import xyz.hyderhadi.shedlha.ui.home.HomeScreenViewModel
import xyz.hyderhadi.shedlha.ui.viewModelFactory
import java.time.LocalDate


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HabitDetailsScreen(
    viewModel: HabitDetailsViewModel = viewModel(factory = HabitDetailsViewModel.Factory),
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HabitDetailsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onEditClick = viewModel::upsertHabit,
        onButtonClick = viewModel::onCheckChange,
        onDeleteClick = viewModel::deleteHabit
    )
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun HabitDetailsScreen(
    modifier: Modifier = Modifier,
    uiState: HabitDetailsScreenUiState,
    onBackClick: () -> Unit,
    onEditClick: (Long, String, String, List<Int>) -> Unit,
    onButtonClick: (Long? , Boolean) -> Unit,
    onDeleteClick: (Long?) -> Unit
) {
    val currentHabit: HabitDetailsModel? = (uiState as? HabitDetailsScreenUiState.Success)?.data
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    Scaffold(
        modifier = modifier
            .fillMaxSize(),
        topBar = {
            HabitDetailsTopBar(
                onBackClick = {
                    onBackClick()
                },
                onEditClick = {
                    showEditDialog = true
                },
                onDeleteClick = {
                    showDeleteDialog = true
                }
            )
        },
        bottomBar = {
            MarkAsDoneButton(
                isDone = currentHabit?.isDone ?: false,
                modifier = Modifier,
                onButtonClick = {
                    onButtonClick(currentHabit?.id, currentHabit?.isDone == true)
                },
                isScheduled = currentHabit?.isScheduled == true
            )
        }
    ) { innerPadding ->
        when(uiState) {
            is HabitDetailsScreenUiState.Success -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding),
                    verticalArrangement = Arrangement.Center
                ) {
                    HabitSummary(
                        habitName = uiState.data.name
                    )
                    HabitScheduleSection(
                        habitSchedule = uiState.data.schedule,
                        habitTrigger = uiState.data.trigger
                    )
                    RecentDaysSection(
                        modifier = Modifier,
                        completions = uiState.data.completions
                    )
                    ProgressSummaryCard(
                        onStreak = uiState.data.streak
                    )
                }
                if (showDeleteDialog) {
                    HabitDeleteDialog(
                        habitName = currentHabit!!.name,
                        onDeleteConfirm = {
                            onDeleteClick(currentHabit.id)
                            showDeleteDialog = false
                            onBackClick()
                        },
                        onDeleteDismiss = { showDeleteDialog = false }
                    )
                }
                if (showEditDialog) {
                    HabitEditDialog(
                        onSaveClick = { habitId, name, trigger, schedule ->
                            onEditClick(
                                habitId,
                                name,
                                trigger,
                                schedule
                            )
                            showEditDialog = false
                        },
                        onDismissClick = {
                            showEditDialog = false
                        },
                        habitDetailsModel = currentHabit
                    )
                }
            }
            is HabitDetailsScreenUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = uiState.throwable.message ?: "Something went bad"
                    )
                }
            }
            is HabitDetailsScreenUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
            }
        }
    }
}