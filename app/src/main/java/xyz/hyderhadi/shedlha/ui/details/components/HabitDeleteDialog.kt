package xyz.hyderhadi.shedlha.ui.details.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun HabitDeleteDialog(
    modifier: Modifier = Modifier,
    habitName: String,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = { },
        confirmButton = {
            Button(
                onClick = {
                    onDeleteConfirm()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Text(
                    text = "Delete habit",
                    style = AppTypography.titleMedium,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDeleteDismiss()
                }
            ) {
                Text(
                    text = "Cancel",
                    style = AppTypography.titleMedium,
                    color = MaterialTheme.colorScheme.primaryContainer
                )
            }
        },
        title = {
            Text(
                text = "Delete habit?",
                style = AppTypography.headlineMedium,
            )
        },
        text = {
            Text(
                text = "\"$habitName\" and all its completion history will be permanently deleted.",
                style = AppTypography.titleMedium,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    )
}