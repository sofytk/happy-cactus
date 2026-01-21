package ru.sochasapps.happycactus.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.sochasapps.happycactus.domain.model.Cactus

@Composable
fun MoodDialog(
    mood: Cactus.Mood?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = mood?.emoji ?: "😐",
                    fontSize = 32.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(text = "Настроение кактуса")
            }
        },
        text = {
            Text(text = mood?.message ?: "Привет! Как дела?")
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Отлично!")
            }
        }
    )
}

@Composable
fun PremiumDialog(
    onDismiss: () -> Unit,
    onPurchase: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFFFD700)
            )
        },
        title = {
            Text(text = "Премиум версия")
        },
        text = {
            Column {
                FeatureItem(text = "✨ Ежедневные уникальные диалоги")
                Spacer(modifier = Modifier.height(4.dp))
                FeatureItem(text = "🎨 Новые скины для кактуса")
                Spacer(modifier = Modifier.height(4.dp))
                FeatureItem(text = "🎵 Успокаивающая музыка")
                Spacer(modifier = Modifier.height(4.dp))
                FeatureItem(text = "📊 Подробная статистика")
                Spacer(modifier = Modifier.height(4.dp))
                FeatureItem(text = "🚫 Без рекламы")
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Всего $2.99/месяц",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Позже")
            }
        },
        confirmButton = {
            Button(onClick = {
                onPurchase()
                onDismiss()
            }) {
                Text("Купить премиум")
            }
        }
    )
}

@Composable
fun FeatureItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "✓",
            color = Color.Green,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(text = text)
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text("Загружаем вашего кактуса...")
        }
    }
}