package xyz.hyderhadi.shedlha.ui.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.hyderhadi.shedlha.ui.theme.AppTypography

@Composable
fun StorageNoteSection(
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
        ) {

            Icon(
                imageVector = Icons.Outlined.Smartphone,
                contentDescription = "",
                modifier = Modifier.size(32.dp).alpha(0.5f)
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = "Your habits stay here",
                style = AppTypography.bodyLarge,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = "Habits and history are local. deleting the app removes this data",
                style = AppTypography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}