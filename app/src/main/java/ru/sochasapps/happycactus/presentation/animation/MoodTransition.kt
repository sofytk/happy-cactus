package ru.sochasapps.happycactus.presentation.animation

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import ru.sochasapps.happycactus.domain.model.Cactus

@Composable
fun MoodTransition(
    currentMood: Cactus.Mood,
    nextMood: Cactus.Mood?,
    modifier: Modifier = Modifier
) {
    val transition = updateTransition(
        targetState = currentMood to nextMood,
        label = "moodTransition"
    )

    val color by transition.animateColor(
        transitionSpec = { tween(1000) },
        label = "moodColor"
    ) { (current, _) -> current.color }

    val scale by transition.animateFloat(
        transitionSpec = {
            if (nextMood != null) {
                keyframes {
                    durationMillis = 1000
                    1f at 0
                    1.2f at 500
                    1f at 1000
                }
            } else {
                spring()
            }
        },
        label = "moodScale"
    ) { (current, next) -> if (next != null && current != next) 1.2f else 1f }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(color = color, shape = CircleShape)
            .size(200.dp)
    )
}