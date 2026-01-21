package ru.sochasapps.happycactus.presentation.animation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BreatheAnimation(
    isActive: Boolean,
    breathPhase: String,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (breathPhase == "Вдох" && isActive) 1.2f else 1f,
        animationSpec = tween(4000, easing = LinearEasing),
        label = "breatheScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isActive) 0.8f else 0.3f,
        animationSpec = tween(1000),
        label = "breatheAlpha"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(
                color = Color.Blue.copy(alpha = alpha),
                shape = CircleShape
            )
            .size(200.dp)
    ) {
        Text(
            text = breathPhase,
            modifier = Modifier.align(Alignment.Center),
            fontSize = 24.sp,
            color = Color.White
        )
    }
}