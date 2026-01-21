package ru.sochasapps.happycactus.presentation.animation


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun WaterAnimation(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    var frame by remember { mutableIntStateOf(0) }

    LaunchedEffect(isActive) {
        if (isActive) {
            while (isActive) {
                delay(100)
                frame = (frame + 1) % 20
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (isActive) {
            repeat(10) { i ->
                val progress = (frame + i * 2) % 20 / 20f
                val y = size.height * progress
                val radius = 10.dp.toPx() * (1 - progress)

                drawCircle(
                    color = Color.Blue.copy(alpha = 0.6f * (1 - progress)),
                    radius = radius,
                    center = Offset(size.width / 2, y)
                )
            }
        }
    }
}