package xyz.hyderhadi.shedlha.ui.settings.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun DailyReminder(
    modifier: Modifier = Modifier,
    notificationEnabled: Boolean,
    onNotificationButtonPress: (Boolean) -> Unit,
    isHapticEnabled: Boolean,
    onNotificationDenied: () -> Unit
) {

    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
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

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if(isGranted) {
                onNotificationButtonPress(true)
            } else {
                onNotificationButtonPress(false)
                onNotificationDenied()
            }
        }



        Switch(
            checked = notificationEnabled,
            onCheckedChange = {
                if(notificationEnabled) {
                    onNotificationButtonPress(false)
                } else {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

                        if(hasPermission) {
                            onNotificationButtonPress(true)
                        } else {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        onNotificationButtonPress(true)
                    }
                }
                if(isHapticEnabled && !notificationEnabled) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ToggleOn)
                } else if(isHapticEnabled) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ToggleOff)
                }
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