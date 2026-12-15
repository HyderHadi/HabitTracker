package xyz.hyderhadi.shedlha.ui.settings

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import xyz.hyderhadi.shedlha.BuildConfig
import xyz.hyderhadi.shedlha.HabitApp
import xyz.hyderhadi.shedlha.ui.settings.components.DailyReminder
import xyz.hyderhadi.shedlha.ui.settings.components.DeleteAllHabitsDialog
import xyz.hyderhadi.shedlha.ui.settings.components.DynamicThemeSwitch
import xyz.hyderhadi.shedlha.ui.settings.components.Footer
import xyz.hyderhadi.shedlha.ui.settings.components.HapticFeedback
import xyz.hyderhadi.shedlha.ui.settings.components.ReminderTime
import xyz.hyderhadi.shedlha.ui.settings.components.SettingsScreenTopBar
import xyz.hyderhadi.shedlha.ui.settings.components.StorageNoteSection
import xyz.hyderhadi.shedlha.ui.settings.components.ThemeSwitch
import xyz.hyderhadi.shedlha.ui.settings.components.TimePickerDialog
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import xyz.hyderhadi.shedlha.ui.viewModelFactory


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SettingsScreen(
    viewModel: SettingsScreenViewModel = viewModel(factory = viewModelFactory {
        SettingsScreenViewModel(
            repository = HabitApp.appModule.habitRepository,
            settingsRepository = HabitApp.appModule.settingsRepository,
            dailyReminderScheduler = HabitApp.appModule.dailyReminderScheduler
        )
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        uiState = uiState,
        onNotificationButtonPress = viewModel::onNotificationSwitchPress,
        onHapticSwitchClick = viewModel::updateHapticFeedbackStatus,
        onThemeChangeClick = viewModel::onThemeChange,
        onDeleteAllHabitsClick = viewModel::deleteAllHabits,
        onDynamicThemeClick = viewModel::onDynamicThemeSwitch,
        updateReminderTime = viewModel::updateReminderTime
    )

}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun SettingsScreen(
    modifier: Modifier = Modifier,
    uiState: SettingsScreenUiState,
    onNotificationButtonPress: (Boolean) -> Unit,
    updateReminderTime: (Int, Int) -> Unit,
    onHapticSwitchClick: (Boolean) -> Unit,
    onThemeChangeClick:(Boolean) -> Unit,
    onDeleteAllHabitsClick: () -> Unit,
    onDynamicThemeClick: (Boolean) -> Unit
) {

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SettingsScreenTopBar()
        }
    ) { innerPadding ->

    Column(
        modifier = Modifier.padding(innerPadding)
    ) {

            var showDeleteAllDialog by remember { mutableStateOf(false) }
            var showTimePickerDialog by remember { mutableStateOf(false) }

            when(uiState) {
                is SettingsScreenUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Preferences",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        )

                        DailyReminder(
                            notificationEnabled = uiState.data.notificationEnabled,
                            onNotificationButtonPress = { isEnabled ->
                                onNotificationButtonPress(isEnabled)
                            },
                            isHapticEnabled = uiState.data.hapticFeedBackEnabled,
                            onNotificationDenied = {

                            }
                        )
                        ReminderTime(
                            updateReminderTime = {
                                showTimePickerDialog = true
                            },
                            reminderTime = uiState.data.reminderTime,
                            notificationEnabled = uiState.data.notificationEnabled
                        )

                        HapticFeedback(
                            isEnabled = uiState.data.hapticFeedBackEnabled,
                            onHapticSwitchClick = { switch ->
                                onHapticSwitchClick(switch)
                            }
                        )

                        ThemeSwitch(
                            isEnabled = uiState.data.isDarkTheme,
                            onThemeChangeClick = { themeStatus ->
                                onThemeChangeClick(themeStatus)
                            }
                        )

                        DynamicThemeSwitch(
                            isEnabled = uiState.data.isDynamicTheme,
                            onThemeChangeClick = { themeStatus ->
                                onDynamicThemeClick(themeStatus)
                            }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = Color.Gray
                        )

                        Text(
                            text = "On this device",
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        )

                        StorageNoteSection()

                        TextButton(
                            onClick = {
                                showDeleteAllDialog = true
                            }
                        ) {
                            Text(
                                text = "Delete all habits data",
                                style = AppTypography.bodyMediumEmphasized,
                                fontWeight = FontWeight(900),
                                color = MaterialTheme.colorScheme.errorContainer
                            )
                        }


                        if(showDeleteAllDialog) {
                            DeleteAllHabitsDialog(
                                onDeleteConfirm = {
                                    onDeleteAllHabitsClick()
                                    showDeleteAllDialog = false
                                },
                                onDeleteDismiss = { showDeleteAllDialog = false }
                            )
                        }

                        if (showTimePickerDialog) {
                            TimePickerDialog(
                                onSave = { hours, minutes ->
                                    updateReminderTime(hours, minutes)
                                    showTimePickerDialog = false
                                },
                                onDismiss = {
                                    showTimePickerDialog = false
                                }
                            )
                        }
                    }
                    Footer(
                        appVersion = BuildConfig.VERSION_NAME,
                        modifier = Modifier.weight(0.2f)
                    )
                }
                is SettingsScreenUiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = uiState.throwable.message ?: "Something went bad"
                        )
                    }
                }
                is SettingsScreenUiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                }
            }
        }
    }
}