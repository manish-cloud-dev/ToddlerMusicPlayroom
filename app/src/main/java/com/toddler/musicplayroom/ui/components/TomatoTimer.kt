package com.toddler.musicplayroom.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun TomatoTimer(modifier: Modifier = Modifier) {
    var seconds by remember { mutableIntStateOf(5 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && seconds > 0) {
            delay(1\_000)
            if (isRunning && seconds > 0) seconds--
        }
        if (isRunning && seconds == 0) isRunning = false
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFFFFF8E1))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(Modifier.width(66.dp).fillMaxHeight()) {
            val cx = size.width / 2f
            val cy = size.height * 0.59f
            val radius = size.minDimension * 0.38f

            drawCircle(Color(0xFFE53935), radius, Offset(cx, cy))
            drawCircle(
                Color(0xFFFF6B5F),
                radius * 0.18f,
                Offset(cx - radius * 0.38f, cy - radius * 0.35f)
            )

            val leaves = Path().apply {
                moveTo(cx, cy - radius * 0.72f)
                lineTo(cx - radius * 0.65f, cy - radius * 1.15f)
                lineTo(cx - radius * 0.12f, cy - radius * 1.02f)
                lineTo(cx, cy - radius * 1.35f)
                lineTo(cx + radius * 0.16f, cy - radius * 1.02f)
                lineTo(cx + radius * 0.68f, cy - radius * 1.15f)
                lineTo(cx + radius * 0.27f, cy - radius * 0.72f)
                close()
            }
            drawPath(leaves, Color(0xFF388E3C))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Tomato time!", color = Color(0xFF9C2F25))
            Text(
                "%02d:%02d".format(seconds / 60, seconds % 60),
                color = Color(0xFF3E2723)
            )
        }

        Button(
            onClick = { isRunning = !isRunning },
            enabled = seconds > 0
        ) {
            Text(if (isRunning) "Pause" else "Start")
        }

        OutlinedButton(
            onClick = {
                isRunning = false
                seconds = 5 * 60
            }
        ) {
            Text("Reset")
        }
    }
}
