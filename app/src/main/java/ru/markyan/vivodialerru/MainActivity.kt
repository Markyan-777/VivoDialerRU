package ru.markyan.vivodialerru

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF000000)
private val Panel = Color(0xFF171717)
private val Muted = Color(0xFF858585)
private val VivoGreen = Color(0xFF35C76F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DialerScreen() }
    }
}

@Composable
fun DialerScreen() {
    var number by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Клавиатура") }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Black,
        surface = Panel,
        primary = VivoGreen
    )) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Black)
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                "Телефон",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(22.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Избранное", "Недавние", "Контакты").forEach {
                    Text(it, color = Muted, fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(20.dp))

            Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (number.isEmpty()) "Введите номер" else number,
                    color = Color.White,
                    fontSize = 30.sp,
                    textAlign = TextAlign.Center
                )
            }

            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("*", "0", "#")
            )

            keys.forEach { line ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    line.forEach { key ->
                        Column(
                            modifier = Modifier
                                .size(82.dp)
                                .clickable { number += key },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(key, color = Color.White, fontSize = 29.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.size(58.dp))
                Box(
                    Modifier.size(66.dp)
                        .background(VivoGreen, CircleShape)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Text("☎", color = Color.White, fontSize = 30.sp)
                }
                Box(
                    Modifier.size(58.dp).clickable {
                        if (number.isNotEmpty()) number = number.dropLast(1)
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⌫", color = Color.White, fontSize = 25.sp)
                }
            }

            Spacer(Modifier.height(22.dp))

            Row(
                Modifier.fillMaxWidth().padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Избранное", "Недавние", "Контакты").forEach {
                    Text(
                        it,
                        color = if (tab == it) VivoGreen else Muted,
                        modifier = Modifier.clickable { tab = it },
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
