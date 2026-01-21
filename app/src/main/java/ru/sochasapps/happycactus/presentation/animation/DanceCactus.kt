package ru.sochasapps.happycactus.presentation.animation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import ru.sochasapps.happycactus.domain.viewModels.DanceViewModel

@Composable
fun DanceAnimation(
    isActive: Boolean,
    danceMove: DanceViewModel.DanceMove?,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isActive && danceMove == DanceViewModel.DanceMove.SPIN) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "danceRotation"
    )

    val offsetX by animateDpAsState(
        targetValue = when (danceMove) {
            DanceViewModel.DanceMove.LEFT -> (-50).dp
            DanceViewModel.DanceMove.RIGHT -> 50.dp
            else -> 0.dp
        },
        animationSpec = tween(500),
        label = "danceOffsetX"
    )

    val offsetY by animateDpAsState(
        targetValue = when (danceMove) {
            DanceViewModel.DanceMove.UP -> (-50).dp
            DanceViewModel.DanceMove.DOWN -> 50.dp
            else -> 0.dp
        },
        animationSpec = tween(500),
        label = "danceOffsetY"
    )

    Box(
        modifier = modifier
            .offset(x = offsetX, y = offsetY)
            .graphicsLayer {
                rotationZ = rotation
            }
    ) {
        // Анимированный кактус
    }
}