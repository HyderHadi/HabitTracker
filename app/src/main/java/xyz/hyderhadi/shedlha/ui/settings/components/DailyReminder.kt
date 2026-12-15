package xyz.hyderhadi.shedlha.ui.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun DailyReminder(
    modifier: Modifier = Modifier,
    notificationEnabled: Boolean,
    onNotificationButtonPress: (Boolean) -> Unit
) {


    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Daily reminder",
                style = AppTypography.bodyLarge
            )

            Text(
                text = "A notification on this device",
                style = AppTypography.bodyMedium,
                color = Color.Gray
            )
        }

        Switch(
            checked = notificationEnabled,
            onCheckedChange = {
                onNotificationButtonPress(!notificationEnabled)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.surfaceVariant,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.Gray,
                checkedBorderColor = Color.White.copy(alpha = 0f),
                uncheckedBorderColor = Color.White.copy(alpha = 0f),
            )
        )
    }
}