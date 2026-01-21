package ru.sochasapps.happycactus.presentation.screens

import ru.sochasapps.happycactus.presentation.components.TopBar
import ru.sochasapps.happycactus.presentation.components.ActionButtons
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.koin.androidx.compose.getViewModel
import ru.sochasapps.happycactus.domain.model.Cactus
import ru.sochasapps.happycactus.domain.viewModels.MainViewModel
import ru.sochasapps.happycactus.domain.viewModels.MusicState
import ru.sochasapps.happycactus.domain.viewModels.MusicViewModel
import ru.sochasapps.happycactus.presentation.components.CactusAvatar
import ru.sochasapps.happycactus.presentation.components.LoadingScreen
import ru.sochasapps.happycactus.presentation.components.MoodDialog
import ru.sochasapps.happycactus.presentation.components.PremiumDialog
import ru.sochasapps.happycactus.presentation.components.StatsCard
import ru.sochasapps.happycactus.ui.theme.HappyCactusTheme
import kotlin.math.sin
import kotlin.random.Random


@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = getViewModel(),
    musicViewModel: MusicViewModel = getViewModel(),
    onNavigateToMeditation: () -> Unit,
    onNavigateToDance: () -> Unit
) {
    val cactus by viewModel.cactusState.collectAsState()
    val showMoodDialog by viewModel.showMoodDialog.collectAsState()
    val showPremiumDialog by viewModel.showPremiumDialog.collectAsState()
    val isWatering by viewModel.isWatering.collectAsState()
    val isDancing by viewModel.isDancing.collectAsState()
    val isMeditation by viewModel.isMeditation.collectAsState()
    val currentAnimation by viewModel.currentAnimation.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val musicState by musicViewModel.musicState.collectAsState()
    val context = LocalContext.current
    var debugAnimation by remember { mutableStateOf("") }
    var debugIsDancing by remember { mutableStateOf(false) }
    var debugIsWatering by remember { mutableStateOf(false) }
    var isZooming by remember { mutableStateOf(false) }

    val cactusScale by animateFloatAsState(
        targetValue = if (isZooming) 2.2f else 1f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "cactusZoom"
    )

    val cactusAlpha by animateFloatAsState(
        targetValue = if (isZooming) 0f else 1f,
        animationSpec = tween(500),
        label = "cactusFade"
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(30 * 60 * 1000)
            viewModel.updateCactusWithDecay()
        }
    }

    if (isLoading) {
        LoadingScreen()
    } else {
        HappyCactusTheme {
            Surface(
                modifier = Modifier
                    .fillMaxSize(),
            ) {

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

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.radialGradient(
                                colors = colors,
                                center = Offset.Unspecified,
                                radius = 1500f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    ParticleBackground()


                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),

                        ) {

                        TopBar(
                            cactus = cactus,
                            onPremiumClick = { viewModel.onPremiumClick() },
                            onVolumeClick = { musicViewModel.toggleMute() },
                            isMuted = musicState.isMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))


                        CactusAvatar(
                            cactus = cactus,
                            isWatering = isWatering || debugIsWatering,
                            isDancing = isDancing || debugIsDancing,
                            isMeditation = isMeditation,
                            currentAnimation = currentAnimation.takeIf { it.isNotEmpty() } ?: debugAnimation,
                            modifier = Modifier.size(350.dp)
                                .graphicsLayer {
                                    scaleX = cactusScale
                                    scaleY = cactusScale
                                    alpha = cactusAlpha
                                }
                        )
                        Spacer(modifier = Modifier.height(32.dp))

                        StatsCard(
                            cactus = cactus,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        ActionButtons(
                            cactus = cactus,
                            onMoodClick = { viewModel.onMoodClick() },
                            onMeditateClick = {
                                isZooming = true
                                onNavigateToMeditation()
                            },
                            onDanceClick = {
                                viewModel.onDanceClick()
                                onNavigateToDance()
                            },
                            onWaterClick = { viewModel.onWaterClick() }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }


                    if (showMoodDialog) {
                        MoodDialog(
                            mood = cactus?.mood,
                            onDismiss = { viewModel.dismissMoodDialog() }
                        )
                    }

                    if (showPremiumDialog) {
                        PremiumDialog(
                            onDismiss = { viewModel.dismissPremiumDialog() },
                            onPurchase = { /* TODO */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ParticleBackground(
    modifier: Modifier = Modifier,
    particleCount: Int = 50,
) {

    val isDarkTheme = isSystemInDarkTheme()
    val colors = remember(isDarkTheme) {
        if (isDarkTheme) {
            listOf(
                Color(0xFFBB86FC).copy(alpha = 0.3f),
                Color(0xFF03DAC6).copy(alpha = 0.3f),
                Color(0xFFCF6679).copy(alpha = 0.3f)
            )
        } else {
            listOf(
                Color(0xFF6200EE).copy(alpha = 0.4f),
                Color(0xFF03DAC6).copy(alpha = 0.4f),
                Color(0xFFB00020).copy(alpha = 0.4f),
                Color(0xFF3700B3).copy(alpha = 0.3f),
                Color(0xFF018786).copy(alpha = 0.4f)
            )
        }
    }
    val particles = remember { generateParticles(particleCount, colors) }
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            time += 0.016f
            delay(16)
        }
    }

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        drawParticles(particles, time, size, isDarkTheme = isDarkTheme)
    }
}

private data class Particle(
    val initialX: Float,
    val initialY: Float,
    val size: Float,
    val speed: Float,
    val color: Color,
    val amplitude: Float,
    val frequency: Float,
    val phase: Float
)

private fun generateParticles(count: Int, colors: List<Color>): List<Particle> {
    return List(count) {
        Particle(
            initialX = Random.nextFloat(),
            initialY = Random.nextFloat(),
            size = Random.nextFloat() * 10 + 2,
            speed = Random.nextFloat() * 0.5f + 0.1f,
            color = colors.random(),
            amplitude = Random.nextFloat() * 20 + 10,
            frequency = Random.nextFloat() * 0.05f + 0.01f,
            phase = Random.nextFloat() * 6.28f
        )
    }
}

private fun DrawScope.drawParticles(
    particles: List<Particle>,
    time: Float,
    canvasSize: Size,
    isDarkTheme: Boolean
) {
    particles.forEach { particle ->

        val x = particle.initialX * canvasSize.width +
                sin(time * particle.speed + particle.phase) * particle.amplitude
        val y =
            (particle.initialY + time * particle.speed * 0.01f) * canvasSize.height % canvasSize.height

        val blendMode = if (isDarkTheme) {
            BlendMode.Screen
        } else {
            BlendMode.Multiply
        }

        drawCircle(
            color = particle.color,
            radius = particle.size,
            center = Offset(x, y.toFloat()),
            blendMode = blendMode
        )
    }
}

//@Composable
//fun MusicControls(
//    musicViewModel: MusicViewModel,
//    musicState: MusicState
//) {
//    LaunchedEffect(musicState.isMuted) {
//        musicViewModel.setVolume(0.1f)
//        if (musicState.isMuted) {
//            musicViewModel.stopMusic()
//        } else {
//            musicViewModel.playBackgroundMusic()
//        }
//    }
//}
//
//@Composable
//fun DebugPanel(
//    currentAnimation: String,
//    debugAnimation: String,
//    isDancing: Boolean,
//    debugIsDancing: Boolean,
//    isWatering: Boolean,
//    debugIsWatering: Boolean,
//    cactus: Cactus?,
//    onAnimationClick: (String) -> Unit,
//    onDanceClick: () -> Unit,
//    onWaterClick: () -> Unit,
//    onClearClick: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Column(
//        modifier = modifier
//            .fillMaxWidth()
//            .padding(8.dp)
//            .background(Color.Black.copy(alpha = 0.7f))
//            .padding(8.dp),
//        horizontalAlignment = Alignment.Start
//    ) {
//        Text(
//            text = "🔧 ДЕБАГ ПАНЕЛЬ",
//            color = Color.White,
//            fontSize = 12.sp,
//
//        )
//
//
//        Text(
//            text = "Состояния:",
//            color = Color.White,
//            fontSize = 10.sp
//        )
//        Text(
//            text = "VM: анимация='$currentAnimation', танец=$isDancing, полив=$isWatering",
//            color = Color.Yellow,
//            fontSize = 10.sp
//        )
//        Text(
//            text = "Локально: анимация='$debugAnimation', танец=$debugIsDancing, полив=$debugIsWatering",
//            color = Color.Cyan,
//            fontSize = 10.sp
//        )
//        Text(
//            text = "Кактус: здоровье=${cactus?.health}, вода=${cactus?.hydration}, счастье=${cactus?.happiness}",
//            color = Color.Green,
//            fontSize = 10.sp
//        )
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        // Кнопки анимаций
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(4.dp)
//        ) {
//            DebugButton(
//                text = "Прыжок",
//                onClick = { onAnimationClick("bounce") },
//                isActive = currentAnimation == "bounce" || debugAnimation == "bounce"
//            )
//            DebugButton(
//                text = "Влево",
//                onClick = { onAnimationClick("bounce_left") },
//                isActive = currentAnimation == "bounce_left" || debugAnimation == "bounce_left"
//            )
//            DebugButton(
//                text = "Вправо",
//                onClick = { onAnimationClick("bounce_right") },
//                isActive = currentAnimation == "bounce_right" || debugAnimation == "bounce_right"
//            )
//            DebugButton(
//                text = "Случайно",
//                onClick = { onAnimationClick("bounce_random") },
//                isActive = currentAnimation == "bounce_random" || debugAnimation == "bounce_random"
//            )
//        }
//
//        // Кнопки действий
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(4.dp)
//        ) {
//            DebugButton(
//                text = if (isDancing || debugIsDancing) "💃 СТОП танец" else "💃 ТАНЕЦ",
//                onClick = onDanceClick,
//                isActive = isDancing || debugIsDancing,
//                color = Color.Magenta
//            )
//            DebugButton(
//                text = if (isWatering || debugIsWatering) "💧 СТОП полив" else "💧 ПОЛИВ",
//                onClick = onWaterClick,
//                isActive = isWatering || debugIsWatering,
//                color = Color.Blue
//            )
//            DebugButton(
//                text = "ОЧИСТИТЬ",
//                onClick = onClearClick,
//                isActive = false,
//                color = Color.Red
//            )
//        }
//    }
//}
//
//@Composable
//fun DebugButton(
//    text: String,
//    onClick: () -> Unit,
//    isActive: Boolean,
//    color: Color = Color.Gray,
//    modifier: Modifier = Modifier
//) {
//
//    Button(
//        onClick = onClick,
//        modifier = modifier,
//        colors = ButtonDefaults.buttonColors(
//            containerColor = if (isActive) color else Color.DarkGray,
//            contentColor = Color.White
//        ),
//        border = BorderStroke(1.dp, if (isActive) Color.White else Color.Transparent)
//    ) {
//        Text(text = text, fontSize = 10.sp)
//    }
//}
