package xyz.hyderhadi.shedlha.ui.settings.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReminderTime(
    modifier: Modifier = Modifier,
    updateReminderTime: () -> Unit,
    notificationEnabled: Boolean,
    reminderTime: Long?
) {

    val reminderTimeAsLocalTime = reminderTime?.let {
        LocalTime.ofSecondOfDay(it)
    }
    val formattedTime = reminderTimeAsLocalTime?.format(
        DateTimeFormatter.ofPattern("h:mm a", LocalLocale.current.platformLocale)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Reminder time",
                style = AppTypography.bodyLarge
            )

            Text(
                text = "A nudge for unfinished habits",
                style = AppTypography.bodyMedium,
                color = Color.Gray
            )
        }

        TextButton(
            onClick = {
                updateReminderTime()
            },
            enabled = notificationEnabled
        ) {
            Text(
                text = if (reminderTime == null) "Press to set time" else "$formattedTime",
                style = AppTypography.bodyMedium
            )
        }
    }
}