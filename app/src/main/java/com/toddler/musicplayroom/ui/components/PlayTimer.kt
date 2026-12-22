package com.toddler.musicplayroom.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun PlayTimer(
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {}
) {
    val playDuration = 5 * 60
    val restDuration = 1 * 60

    var isRest by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(playDuration) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1_000)
            if (isRunning && remainingSeconds > 0) {
                remainingSeconds--
            }
        }

        if (isRunning && remainingSeconds == 0) {
            isRunning = false
            onFinished()
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val label = if (isRest) "Rest time" else "Play time"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = label, fontSize = 20.sp)
        Spacer(Modifier.height(8.dp))

        Text(
            text = "%d:%02d".format(minutes, seconds),
            fontSize = 42.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { isRunning = !isRunning },
                enabled = remainingSeconds > 0
            ) {
                Text(if (isRunning) "Pause" else "Start")
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                    remainingSeconds = if (isRest) restDuration else playDuration
                }
            ) {
                Text("Reset")
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                isRunning = false
                isRest = !isRest
                remainingSeconds = if (isRest) restDuration else playDuration
            }
        ) {
            Text(if (isRest) "Switch to play" else "Switch to rest")
        }
    }
}
