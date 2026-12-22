package com.toddler.musicplayroom.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.toddler.musicplayroom.audio.SoundEngine
import com.toddler.musicplayroom.ui.components.ParentGateBackButton
import kotlin.random.Random

private data class GlowDot(
    val pos: Offset,
    val color: Color,
    var life: Float = 1f,
    val radius: Float
)

@Composable
fun FingerPaintSynthScreen(
    soundEngine: SoundEngine,
    onBack: () -> Unit
) {
    val neonPalette = remember {
        listOf(
            Color(0xFF00E5FF),
            Color(0xFFFF4081),
            Color(0xFF76FF03),
            Color(0xFFFFEA00),
            Color(0xFFE040FB)
        )
    }

    val stars = remember {
        List(45) {
            Triple(Random.nextFloat(), Random.nextFloat(), 2f + Random.nextFloat() * 4f)
        }
    }
    val trailDots = remember { mutableStateListOf<GlowDot>() }

    DisposableEffect(Unit) {
        onDispose { soundEngine.stopAllSynthVoices() }
    }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos {
                val iter = trailDots.listIterator()
                while (iter.hasNext()) {
                    val dot = iter.next()
                    dot.life -= 0.022f
                    if (dot.life <= 0f) iter.remove()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF090D26), Color(0xFF1A103C))
                )
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)

                        event.changes.forEach { change ->
                            val idInt = change.id.value.toInt()
                            if (change.pressed) {
                                val nx = (change.position.x / w).coerceIn(0f, 1f)
                                val ny = (change.position.y / h).coerceIn(0f, 1f)
                                soundEngine.updateSynthVoice(idInt, ny, nx)

                                val color = neonPalette[kotlin.math.abs(idInt) % neonPalette.size]
                                trailDots.add(
                                    GlowDot(
                                        pos = change.position,
                                        color = color,
                                        radius = 34f
                                    )
                                )
                                change.consume()
                            } else {
                                soundEngine.stopSynthVoice(idInt)
                            }
                        }

                        if (event.changes.none { it.pressed }) {
                            soundEngine.stopAllSynthVoices()
                            break
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            stars.forEach { (sx, sy, r) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = r,
                    center = Offset(sx * size.width, sy * size.height)
                )
            }
            trailDots.forEach { dot ->
                val alpha = dot.life.coerceIn(0f, 1f)
                drawCircle(
                    color = dot.color.copy(alpha = alpha * 0.35f),
                    radius = dot.radius * (1.5f - alpha * 0.4f),
                    center = dot.pos
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = dot.radius * 0.45f * alpha,
                    center = dot.pos
                )
            }
        }

        ParentGateBackButton(onBackConfirmed = onBack)
    }
}
