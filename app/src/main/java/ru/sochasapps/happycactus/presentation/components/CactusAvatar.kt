package ru.sochasapps.happycactus.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.sochasapps.happycactus.domain.model.Cactus
import ru.sochasapps.happycactus.domain.viewModels.DanceViewModel
import ru.sochasapps.happycactus.presentation.animation.DanceAnimation
import ru.sochasapps.happycactus.presentation.animation.WaterAnimation
import ru.sochasapps.happycactus.R
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CactusAvatar(
    cactus: Cactus?,
    isWatering: Boolean,
    isDancing: Boolean,
    isMeditation: Boolean,
    currentAnimation: String,
    modifier: Modifier = Modifier
) {
    val currentMood = remember(cactus?.hydration, cactus?.happiness, cactus?.health) {
        Cactus.Mood.fromHealth(
            cactus?.health, cactus?.hydration,
            happiness = cactus?.happiness
        )
    }
    var idleEnable by remember { mutableStateOf(true) }
    var idleEnableJump by remember { mutableStateOf(false) }

    var showHeart by remember { mutableStateOf(false) }

    val imagePainter = painterResource(id = currentMood.spriteRes)



    LaunchedEffect(Unit) {
        while (true) {
            idleEnable = true
            delay(20_000)
            idleEnable = false
            idleEnableJump = true
            delay(2_000)
            idleEnableJump = false
            delay(20_000)
        }
    }


    val infiniteTransition = rememberInfiniteTransition(label = "breathing")

    val bounceProgress by animateFloatAsState(
        targetValue = if (currentAnimation.startsWith("bounce")) 1f else 0f,
        animationSpec = if (currentAnimation.startsWith("bounce")) {
            infiniteRepeatable(
                animation = tween(
                    durationMillis = when (currentAnimation) {
                        "bounce" -> 500
                        "bounce_left", "bounce_right" -> 600
                        "bounce_random" -> 800
                        else -> 500
                    },
                    easing = when (currentAnimation) {
                        "bounce" -> LinearEasing
                        "bounce_left", "bounce_right" -> FastOutSlowInEasing
                        "bounce_random" -> LinearEasing
                        else -> FastOutSlowInEasing
                    }
                ),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            tween(300)
        },
        label = "bounceProgress"
    )


    val idleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleScale"
    )

    val idleRotation by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleRotation"
    )


    val verticalOffset = with(LocalDensity.current) {
        ((-30).dp * bounceProgress).toPx()
    }

    val horizontalOffset = with(LocalDensity.current) {
        when (currentAnimation) {
            "bounce_left" -> ((-20).dp * bounceProgress).toPx()
            "bounce_right" -> (20.dp * bounceProgress).toPx()
            "bounce_random" -> (15.dp * sin(bounceProgress * Math.PI.toFloat() * 2)).toPx()
            else -> 0f
        }
    }

    val myRotationZ = when (currentAnimation) {
        "bounce_left" -> -10f * bounceProgress
        "bounce_right" -> 10f * bounceProgress
        else -> 0f
    }


    val danceRotationX by animateFloatAsState(
        targetValue = if (isDancing) 15f else 0f,
        animationSpec = if (isDancing) {
            infiniteRepeatable(
                animation = tween(500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            tween(300)
        },
        label = "danceRotationX"
    )

    val danceRotationY by animateFloatAsState(
        targetValue = if (isDancing) 15f else 0f,
        animationSpec = if (isDancing) {
            infiniteRepeatable(
                animation = tween(700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            tween(300)
        },
        label = "danceRotationY"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        WaterRings(
            modifier
                .size(170.dp)
                .offset(y = 100.dp)
        )


        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {

                    scaleX = if (idleEnable && !isMeditation) idleScale else 1f
                    scaleY = if (idleEnable && !isMeditation) idleScale else 1f
                    rotationZ = if (idleEnableJump) idleRotation else 0f


                    translationY = -verticalOffset
                    translationX = horizontalOffset
                    rotationZ += myRotationZ


                    rotationX = danceRotationX
                    rotationY = danceRotationY

                },
            contentAlignment = Alignment.Center
        ) {

            Image(
                painter = imagePainter,
                contentDescription = "Кактус ${currentMood.name}",
                modifier = Modifier
                    .fillMaxSize(if (isMeditation) 0.8f else 1f)
                    .clickable(indication = null, interactionSource = remember{ MutableInteractionSource() }) {
                        showHeart = true
                    },
                contentScale = ContentScale.Fit
            )

            if (showHeart) {
                HeartAnimation(
                    modifier = Modifier.fillMaxSize(),
                    onFinish = { showHeart = false }
                )
            }

            if (isWatering) {
                WaterAnimation(
                    isActive = true,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (isDancing) {
                DanceAnimation(
                    isActive = true,
                    danceMove = DanceViewModel.DanceMove.SPIN,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }


        if ((cactus?.hydration ?: 100) < 30 || (cactus?.happiness ?: 100) < 30) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(16.dp)
                    .background(Color.Red.copy(alpha = 0.7f), CircleShape)
            )

        }

    }
}

@Composable
fun WaterRings(
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "water_rings")

    val scale by transition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rings_scale"
    )

    Canvas(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale * 0.2f
            }
    ) {
        val center = Offset(size.width / 2, size.height / 2)

        val radii = listOf(0.35f, 0.5f, 0.75f)
        val alphas = listOf(0.1f, 0.06f, 0.04f)

        radii.forEachIndexed { index, radius ->
            drawCircle(
                color = Color.Black.copy(alpha = alphas[index]),
                radius = size.minDimension * radius,
                center = center,
                style = Stroke(
                    width = 3.dp.toPx()
                )
            )
        }
    }
}

@Composable
fun HeartAnimation(modifier: Modifier, onFinish: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "hearts")
    val xPos1 by remember{ mutableStateOf(Random.nextInt(-60, 0))}
    val xPos2 by remember{ mutableStateOf(Random.nextInt(0, 60))}
    val offsetY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -120f,
        animationSpec = infiniteRepeatable(tween(1200)),
        label = "offsetY"
    )

    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1200)),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        delay(1200)
        onFinish()
    }

    Box(modifier, contentAlignment = Alignment.Center) {
        Text(
            "❤️",
            fontSize = 24.sp,
            modifier = Modifier
                .offset(x = (xPos1).dp, y = offsetY.dp)
                .alpha(alpha)
        )
        Text(
            "❤️",
            fontSize = 24.sp,
            modifier = Modifier
                .offset(x = (xPos2).dp, y = offsetY.dp)
                .alpha(alpha)
        )
    }
}
