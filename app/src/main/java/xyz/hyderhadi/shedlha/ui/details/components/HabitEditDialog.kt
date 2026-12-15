package xyz.hyderhadi.shedlha.ui.details.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.domain.model.HabitDetailsModel
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun HabitEditDialog(
    modifier: Modifier = Modifier,
    onSaveClick: (Long, String, String, List<Int>) -> Unit,
    onDismissClick: () -> Unit,
    habitDetailsModel: HabitDetailsModel?,
    isHapticEnabled: Boolean
) {

    var habitName by remember { mutableStateOf(habitDetailsModel!!.name) }
    var habitTrigger by remember { mutableStateOf(habitDetailsModel!!.trigger) }
    var showMultipleDays by remember { mutableStateOf(false) }
    var schedule by rememberSaveable { mutableStateOf(listOf(1,2,3,4,5,6,7)) }
    var inputError by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current

    AlertDialog(
        onDismissRequest = {},
        confirmButton = {
            Button(
                onClick = {
                    if(habitName.isBlank()) {
                        inputError = true
                    } else {
                        if(!schedule.isEmpty()) {
                            onSaveClick(
                                habitDetailsModel!!.id,
                                habitName,
                                habitTrigger,
                                schedule
                            )
                        }
                    }
                }
            ) {
                Text(
                    text = "Save"
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissClick()
                }
            ) {
                Text(
                    text = "Cancel"
                )
            }
        },
        title = {
            Text(
                text = "Edit habit",
                style = AppTypography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                OutlinedTextField(
                    value = habitName,
                    onValueChange = {
                        habitName = it
                    },
                    label = {
                        if(inputError) {
                            Text(
                                text = "Input a habit name"
                            )
                        } else {
                            Text(
                                text = "Habit name"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    isError = inputError,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        errorBorderColor = MaterialTheme.colorScheme.errorContainer
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                    ) {
                        Text(
                            text = "Repeat"
                        )
                        val options = listOf("Every day", "Specific days")
                        var selectedIndex by remember { mutableIntStateOf(0) }
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            options.forEachIndexed { index, option ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index, count = options.size
                                    ),
                                    onClick = {
                                        selectedIndex = index
                                        if(index == 1) {
                                            schedule = emptyList()
                                            showMultipleDays = true
                                        } else {
                                            showMultipleDays = false
                                            schedule = listOf(1,2,3,4,5,6,7)
                                        }
                                    },
                                    selected = selectedIndex == index
                                ) {
                                    Text(
                                        text = option
                                    )
                                }
                            }
                        }
                        if(showMultipleDays) {
                            val options = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Days of the week"
                            )
                            Text(
                                text = "Select at least one day",
                                style = AppTypography.bodyMedium,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            MultiChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .wrapContentWidth()
                            ) {
                                options.forEachIndexed { index, label ->
                                    val day = index + 1
                                    SegmentedButton(
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = options.size
                                        ),
                                        checked = day in schedule,
                                        onCheckedChange = { checked ->
                                            schedule = if(checked) {
                                                (schedule + day).distinct().sorted()
                                            } else {
                                                schedule - day
                                            }
                                            if(isHapticEnabled) {
                                                hapticFeedback.performHapticFeedback(
                                                    HapticFeedbackType.SegmentTick)
                                            }
                                        }
                                    ) {
                                        Text(label)
                                    }
                                }
                            }
                        }

                    }
                }

                OutlinedTextField(
                    value = habitTrigger,
                    onValueChange = {
                        habitTrigger = it
                    },
                    label = {
                        Text(
                            text = "Habit trigger(Where & When)"
                        )
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    isError = inputError,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        errorBorderColor = MaterialTheme.colorScheme.errorContainer
                    )
                )
                Text(
                    text = "Link your habit to a place and time",
                    style = AppTypography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    )

}