package ru.sochasapps.happycactus.presentation.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel
import ru.sochasapps.happycactus.R
import ru.sochasapps.happycactus.domain.viewModels.DanceViewModel
import ru.sochasapps.happycactus.ui.theme.HappyCactusTheme

@Composable
fun DanceScreen(
    viewModel: DanceViewModel = koinViewModel(),
    onBack: () -> Unit
) {
    val danceState by viewModel.danceState.collectAsState()
    val danceMoves by viewModel.danceMoves.collectAsState()
    val score by viewModel.score.collectAsState()

   HappyCactusTheme {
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
            modifier = Modifier.fillMaxSize() .background(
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
                   ,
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
                        text = "Танец с кактусом",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(modifier = Modifier.width(48.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))


                DancingCactus(
                    danceState = danceState,
                    currentMove = danceMoves.firstOrNull(),
                    modifier = Modifier.size(230.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))


                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = "Счет: $score",
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))


                if (danceMoves.isNotEmpty()) {
                    Text(
                        text = "Следующее движение:",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = getMoveText(danceMoves.first()),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                DanceControls(
                    danceState = danceState,
                    onMoveClick = { move ->
                        viewModel.onMovePerformed(move)
                    },
                    onStartClick = { viewModel.startDance() },
                    onStopClick = {
                        viewModel.stopDance()
                        onBack()
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (danceState == DanceViewModel.DanceState.DANCING) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFE91E63)
                    )
                }
            }
        }
    }
}

@Composable
fun DancingCactus(
    danceState: DanceViewModel.DanceState,
    currentMove: DanceViewModel.DanceMove?,
    modifier: Modifier = Modifier
) {
    val rotation = remember { Animatable(0f) }
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }


    var previousDanceState by remember { mutableStateOf(danceState) }
    var previousMove by remember { mutableStateOf(currentMove) }

    LaunchedEffect(danceState, currentMove) {
        if (previousDanceState == DanceViewModel.DanceState.DANCING &&
            danceState != DanceViewModel.DanceState.DANCING) {
            rotation.snapTo(0f)
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
        }

        if (danceState == DanceViewModel.DanceState.DANCING &&
            currentMove != null &&
            (previousDanceState != danceState || previousMove != currentMove)) {

            rotation.stop()
            offsetX.stop()
            offsetY.stop()

            when (currentMove) {
                DanceViewModel.DanceMove.SPIN -> {
                    rotation.snapTo(0f)
                    rotation.animateTo(
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        )
                    )
                }
                DanceViewModel.DanceMove.LEFT -> {
                    offsetX.snapTo(0f)
                    offsetX.animateTo(-50f, tween(500))
                }
                DanceViewModel.DanceMove.RIGHT -> {
                    offsetX.snapTo(0f)
                    offsetX.animateTo(50f, tween(500))
                }
                DanceViewModel.DanceMove.UP -> {
                    offsetY.snapTo(0f)
                    offsetY.animateTo(-50f, tween(500))
                }
                DanceViewModel.DanceMove.DOWN -> {
                    offsetY.snapTo(0f)
                    offsetY.animateTo(50f, tween(500))
                }
            }
        }

        previousDanceState = danceState
        previousMove = currentMove
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .graphicsLayer {
                translationX = offsetX.value
                translationY = offsetY.value
                rotationZ = rotation.value
            },
        contentAlignment = Alignment.Center
    ) {
        val cactusImage = painterResource(id = R.drawable.happy_cactus)

        Image(
            painter = cactusImage,
            contentDescription = "Танцующий кактус",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun DanceControls(
    danceState: DanceViewModel.DanceState,
    onMoveClick: (DanceViewModel.DanceMove) -> Unit,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (danceState) {
            DanceViewModel.DanceState.IDLE -> {
                Button(
                    onClick = onStartClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Начать танец (30 сек)")
                }
            }

            DanceViewModel.DanceState.DANCING -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                        DanceMoveButton(
                            move = DanceViewModel.DanceMove.UP,
                            onClick = onMoveClick
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        DanceMoveButton(
                            move = DanceViewModel.DanceMove.LEFT,
                            onClick = onMoveClick
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        DanceMoveButton(
                            move = DanceViewModel.DanceMove.SPIN,
                            onClick = onMoveClick
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        DanceMoveButton(
                            move = DanceViewModel.DanceMove.RIGHT,
                            onClick = onMoveClick
                        )
                    Spacer(modifier = Modifier.width(8.dp))
                        DanceMoveButton(
                            move = DanceViewModel.DanceMove.DOWN,
                            onClick = onMoveClick
                        )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onStopClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Завершить танец")
                }
            }

            DanceViewModel.DanceState.COMPLETED -> {
                Button(
                    onClick = onStopClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Done, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Танец завершен!")
                }
            }
        }
    }
}

@Composable
fun DanceMoveButton(
    move: DanceViewModel.DanceMove,
    onClick: (DanceViewModel.DanceMove) -> Unit
) {
    Button(
        onClick = { onClick(move) },
        modifier = Modifier.size(70.dp)
    ) {
        Text(
            text = getMoveEmoji(move),
            fontSize = 24.sp
        )
    }
}

private fun getMoveText(move: DanceViewModel.DanceMove): String {
    return when (move) {
        DanceViewModel.DanceMove.LEFT -> "← ВЛЕВО"
        DanceViewModel.DanceMove.RIGHT -> "→ ВПРАВО"
        DanceViewModel.DanceMove.UP -> "↑ ВВЕРХ"
        DanceViewModel.DanceMove.DOWN -> "↓ ВНИЗ"
        DanceViewModel.DanceMove.SPIN -> "↻ КРУТИТЬ"
    }
}

private fun getMoveEmoji(move: DanceViewModel.DanceMove): String {
    return when (move) {
        DanceViewModel.DanceMove.LEFT -> "←"
        DanceViewModel.DanceMove.RIGHT -> "→"
        DanceViewModel.DanceMove.UP -> "↑"
        DanceViewModel.DanceMove.DOWN -> "↓"
        DanceViewModel.DanceMove.SPIN -> "↻"
    }
}