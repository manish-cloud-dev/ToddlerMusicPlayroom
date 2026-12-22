package com.toddler.musicplayroom.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import com.toddler.musicplayroom.audio.SoundEngine
import com.toddler.musicplayroom.ui.components.ParentGateBackButton
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FollowLightsPianoScreen(
    soundEngine: SoundEngine,
    onBack: () -> Unit
) {
    // Twinkle Twinkle Little Star mapped to C4(0), D4(1), E4(2), G4(3), A4(4)
    val twinkleMelody = remember {
        listOf(
            0, 0, 3, 3, 4, 4, 3,
            2, 2, 1, 1, 0,
            3, 3, 2, 2, 1,
            3, 3, 2, 2, 1,
            0, 0, 3, 3, 4, 4, 3,
            2, 2, 1, 1, 0
        )
    }

    val keyColors = remember {
        listOf(
            Color(0xFFFF6E6E),
            Color(0xFFFFB74D),
            Color(0xFFFFF176),
            Color(0xFF81C784),
            Color(0xFF64B5F6),
            Color(0xFFBA68C8)
        )
    }

    var songStep by remember { mutableIntStateOf(0) }
    val targetKey = twinkleMelody[songStep]
    val keyPressDepth = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f) }
    val activePointers = remember { mutableStateMapOf<Long, Int>() }

    val pulseTransition = rememberInfiniteTransition(label = "fireflyPulse")
    val starScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "starScale"
    )

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos {
                for (i in 0..5) {
                    if (keyPressDepth[i] > 0f) {
                        keyPressDepth[i] = (keyPressDepth[i] - 0.08f).coerceAtLeast(0f)
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B1F3B))
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val keyW = size.width / 6f

                        event.changes.forEach { change ->
                            if (change.pressed) {
                                val keyIdx = (change.position.x / keyW).toInt().coerceIn(0, 5)
                                val prevKey = activePointers[change.id.value]
                                if (prevKey == null) {
                                    activePointers[change.id.value] = keyIdx
                                    keyPressDepth[keyIdx] = 1f
                                    soundEngine.playPentatonicNote(keyIdx, isPiano = true)

                                    // Wait-for-input progression: advance only when target key is hit
                                    if (keyIdx == twinkleMelody[songStep]) {
                                        songStep = (songStep + 1) % twinkleMelody.size
                                    }
                                }
                                change.consume()
                            } else {
                                activePointers.remove(change.id.value)
                            }
                        }
                        if (event.changes.none { it.pressed }) break
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val keyW = size.width / 6f
            val gap = 10f

            for (i in 0..5) {
                val isTarget = (i == targetKey)
                val pressOffset = keyPressDepth[i] * 18f
                val left = i * keyW + gap
                val width = keyW - gap * 2
                val top = 28f + pressOffset
                val height = size.height - 48f - pressOffset

                drawRoundRect(
                    color = if (isTarget) keyColors[i] else keyColors[i].copy(alpha = 0.72f),
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(28f, 28f)
                )

                // Subtle white piano highlight strip at top
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(left + 12f, top + 12f),
                    size = Size(width - 24f, height * 0.22f),
                    cornerRadius = CornerRadius(18f, 18f)
                )

                if (isTarget) {
                    val cx = i * keyW + keyW / 2f
                    val cy = size.height * 0.58f
                    drawCircle(
                        color = Color(0xFFFFF59D).copy(alpha = 0.45f),
                        radius = 68f * starScale,
                        center = Offset(cx, cy)
                    )
                    val starPath = createStarPath(cx, cy, 42f * starScale, 20f * starScale)
                    drawPath(starPath, Color(0xFFFFEB3B))
                }
            }
        }

        ParentGateBackButton(onBackConfirmed = onBack)
    }
}

private fun createStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36.0) - 90.0)
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
