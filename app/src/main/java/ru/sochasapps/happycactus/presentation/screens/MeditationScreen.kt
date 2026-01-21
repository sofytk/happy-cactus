package ru.sochasapps.happycactus.presentation.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import ru.sochasapps.happycactus.R
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.getViewModel
import ru.sochasapps.happycactus.domain.viewModels.MainViewModel
import ru.sochasapps.happycactus.domain.viewModels.MeditationViewModel
import ru.sochasapps.happycactus.ui.theme.HappyCactusTheme


@Composable
fun MeditationScreen(
    viewModel: MeditationViewModel = getViewModel(),
    mainViewModel: MainViewModel = getViewModel(),
    onBack: () -> Unit
) {
    val meditationState by viewModel.meditationState.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val breathPhase by viewModel.breathPhase.collectAsState()

    val isMeditating = meditationState == MeditationViewModel.MeditationState.MEDITATING



    HappyCactusTheme() {
        val colors = if(isSystemInDarkTheme()){
            listOf(
                Color(0xFF4A4A4A),
                Color(0xFF2D2D2D),
                Color(0xFF1A1A1A)
            )
        } else {
            listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF5F5F5),
                Color(0xFFE0E0E0)
            )
        }
        Surface(
            modifier = Modifier.fillMaxSize().background(
                brush = Brush.radialGradient(
                    colors = colors,
                    center = Offset.Unspecified,
                    radius = 1500f
                )
            )
        ) {
            ParticleBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }

                    Text(
                        text = "Медитация",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(modifier = Modifier.width(48.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))


                MeditationCactus(
                    breathPhase = breathPhase,
                    isMeditating = isMeditating
                )

                Spacer(modifier = Modifier.height(32.dp))


                Text(
                    text = formatTime(timeLeft),
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))


                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = breathPhase,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )


                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (meditationState) {
                        MeditationViewModel.MeditationState.IDLE -> {
                            Button(
                                onClick = { viewModel.startMeditation(1) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Начать 1 мин")
                            }

                            Button(
                                onClick = { viewModel.startMeditation(3) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("3 минуты")
                            }
                        }

                        MeditationViewModel.MeditationState.MEDITATING -> {
                            Button(
                                onClick = { viewModel.pauseMeditation() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Pause, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Пауза")
                            }

                            Button(
                                onClick = { viewModel.stopMeditation() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Стоп")
                            }
                        }

                        MeditationViewModel.MeditationState.PAUSED -> {
                            Button(
                                onClick = { viewModel.resumeMeditation() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Продолжить")
                            }

                            Button(
                                onClick = { viewModel.stopMeditation() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Завершить")
                            }
                        }

                        MeditationViewModel.MeditationState.COMPLETED -> {
                            Button(
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Отлично! Вернуться")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))


                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Инструкция",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "• Сядьте удобно\n" +
                                    "• Дышите в такт с кактусом\n" +
                                    "• 4 секунды вдох через нос\n" +
                                    "• 4 секунды выдох через рот\n" +
                                    "• Расслабьте тело и мысли",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun MeditationCactus(
    breathPhase: String,
    isMeditating: Boolean,
    modifier: Modifier = Modifier
) {

    val infiniteTransition = rememberInfiniteTransition(label = "meditationBreathing")


    val breathScale by infiniteTransition.animateFloat(
        initialValue = if (isMeditating) 0.95f else 1f,
        targetValue = if (isMeditating) 1.05f else 1f,
        animationSpec = if (isMeditating) {
            infiniteRepeatable(
                animation = tween(
                    durationMillis = 4000,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            infiniteRepeatable(tween(300))
        },
        label = "breathScale"
    )

    val breathFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isMeditating) -12f else 0f,
        animationSpec = if (isMeditating) {
            infiniteRepeatable(
                animation = tween(
                    durationMillis = 4000,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            infiniteRepeatable(tween(300))
        },
        label = "breathFloat"
    )


    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = if (isMeditating) 0.1f else 0f,
        targetValue = if (isMeditating) 0.3f else 0f,
        animationSpec = if (isMeditating) {
            infiniteRepeatable(
                animation = tween(
                    durationMillis = 4000,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            infiniteRepeatable( tween(300))
        },
        label = "auraAlpha"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        if (isMeditating) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4CAF50).copy(alpha = auraAlpha),
                            Color(0xFF4CAF50).copy(alpha = auraAlpha * 0.5f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.6f
                    ),
                    center = center,
                    radius = size.minDimension * 0.6f,
                    blendMode = BlendMode.Screen
                )

                for (i in 0..2) {
                    val waveProgress = (auraAlpha - 0.1f) * (1f - i * 0.3f)
                    drawCircle(
                        color = Color(0xFF4CAF50).copy(alpha = waveProgress * 0.3f),
                        center = center,
                        radius = size.minDimension * 0.5f * (1f + i * 0.2f),
                        style = Stroke(width = 3f * (1f - i * 0.3f))
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize(0.4f)
                .graphicsLayer {
                    translationY = breathFloat.dp.toPx()
                    scaleX = breathScale
                    scaleY = breathScale
                },
            contentAlignment = Alignment.Center
        ) {

            val cactusImage = painterResource(id = R.drawable.meditate_cactus)

            Image(
                painter = cactusImage,
                contentDescription = "Медитирующий кактус",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )


            if (isMeditating) {
                Text(
                    text = "",
                    fontSize = 72.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        if (isMeditating) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 20.dp)
                    .background(
                        color = if (breathPhase == "Вдох")
                            Color.Green.copy(alpha = 0.7f)
                        else
                            Color.Blue.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = breathPhase,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
@Composable
fun BreathIndicator(breathPhase: String) {
    val targetScale = if (breathPhase == "Вдох") 1.2f else 0.8f

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(4000),
        label = "breathIndicatorScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = breathPhase,
            fontSize = 20.sp,
            color = if (breathPhase == "Вдох") Color.Green else Color.Blue,
            fontWeight = FontWeight.Medium
        )

        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(
                    color = if (breathPhase == "Вдох")
                        Color.Green.copy(alpha = 0.7f)
                    else
                        Color.Blue.copy(alpha = 0.7f),
                    shape = CircleShape
                )
        )
    }
}
private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}