package xyz.hyderhadi.shedlha.ui.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.BlendMode.Companion.Screen
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import xyz.hyderhadi.shedlha.ui.habits.components.AddHabitAlertDialog
import xyz.hyderhadi.shedlha.ui.theme.AppTypography
import xyz.hyderhadi.shedlha.ui.theme.SHEDLHATheme

@Composable
fun HabitDetailsTopBar(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick:() -> Unit
) {
    var showOptions by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
        ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
            ) {
            IconButton(
                onClick = {
                    onBackClick()
                },
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
            Text(
                text = "Habits details",
                style = AppTypography.titleLarge
            )
        }

        IconButton(
            onClick = {
                showOptions = true
            }
        ) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = null,
                modifier = Modifier.size(32.dp).alpha(0.5f)
            )
            if(showOptions) {
                DropdownMenu(
                    expanded = true,
                    onDismissRequest = { showOptions = false },
                    modifier = Modifier
                        .weight(1f)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Edit habit",
                                style = AppTypography.titleSmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                            )
                        },
                        onClick = {
                            onEditClick()
                            showOptions = false
                        },
                        modifier = Modifier.width(148.dp)
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Delete habit",
                                style = AppTypography.titleSmall,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                            )
                        },
                        onClick = {
                            onDeleteClick()
                            showOptions = false
                        },
                        modifier = Modifier.width(148.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DefaultPreview() {
    SHEDLHATheme {
        HabitDetailsTopBar(
            onBackClick = {},
            onEditClick = {},
            onDeleteClick = {}
        )
    }
}