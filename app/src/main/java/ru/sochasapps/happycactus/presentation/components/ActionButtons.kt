package ru.sochasapps.happycactus.presentation.components


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.sochasapps.happycactus.domain.model.Cactus

@Composable
fun ActionButtons(
    cactus: Cactus?,
    onMoodClick: () -> Unit,
    onMeditateClick: () -> Unit,
    onDanceClick: () -> Unit,
    onWaterClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ActionButton(
                icon = Icons.Default.Mood,
                text = "Настроение",
                enabled = true,
                onClick = onMoodClick,
                color = Color(0xFFFF9800)
            )

            ActionButton(
                icon = Icons.Default.SelfImprovement,
                text = "Медитация",
                enabled = cactus?.canMeditate != false,
                onClick = onMeditateClick,
                color = Color(0xFF2196F3)
            )
            ActionButton(
                icon = Icons.Default.MusicNote,
                text = "Танец",
                enabled = cactus?.canDance != false,
                onClick = onDanceClick,
                color = Color(0xFFE91E63)
            )

            ActionButton(
                icon = Icons.Default.WaterDrop,
                text = "Полить",
                enabled = cactus?.canWater != false,
                onClick = onWaterClick,
                color = Color(0xFF03A9F4)
            )
        }

    }
}


