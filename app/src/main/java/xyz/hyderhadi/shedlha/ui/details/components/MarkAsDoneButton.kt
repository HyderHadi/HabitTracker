package xyz.hyderhadi.shedlha.ui.details.components

import android.R.attr.enabled
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.home.components.currentDay
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MarkAsDoneButton(
    modifier: Modifier = Modifier,
    isDone: Boolean,
    onButtonClick: () -> Unit,
    isScheduled: Boolean,
    isHapticEnabled: Boolean
) {

    val hapticFeedback = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isScheduled) {
            Text(
                text = "${currentDay.format(DateTimeFormatter.ofPattern("MMM d"))}. ${if(isDone) "Completed" else "Not completed"}",
                style = AppTypography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = {
                    onButtonClick()
                    if(isHapticEnabled && isDone) {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                    } else if(isHapticEnabled) {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .size(56.dp),
                enabled = true
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = ""
                    )
                    Text(
                        text = "Mark undone"
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = ""
                    )
                    Text(
                        text = "Mark today complete"
                    )
                }
            }
        } else {
            Text(
                text = "${currentDay.format(DateTimeFormatter.ofPattern("MMM d"))}. Not scheduled",
                style = AppTypography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = {
                    onButtonClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .size(56.dp),
                enabled = false
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = ""
                )
                Text(
                    text = "Mark today complete"
                )
            }
        }
    }
}