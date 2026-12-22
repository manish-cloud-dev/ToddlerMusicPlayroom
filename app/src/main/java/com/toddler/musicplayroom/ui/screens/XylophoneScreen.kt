package com.toddler.musicplayroom.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.toddler.musicplayroom.audio.SoundEngine
import com.toddler.musicplayroom.ui.components.ParentGateBackButton
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class XyloParticle(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    var life: Float = 1f
)

@Composable
fun XylophoneScreen(
    soundEngine: SoundEngine,
    onBack: () -> Unit
) {
    val barColors = remember {
        listOf(
            Color(0xFFFF5252),
            Color(0xFFFF9800),
            Color(0xFFFFEB3B),
            Color(0xFF4CAF50),
            Color(0xFF29B6F6),
            Color(0xFFAB47BC)
        )
    }

    val activePointersPerBar = remember { mutableStateMapOf<Long, Int>() }
    val barHitPulse = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f) }
    val particles = remember { mutableStateListOf<XyloParticle>() }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos {
                for (i in 0..5) {
                    if (barHitPulse[i] > 0f) {
                        barHitPulse[i] = (barHitPulse[i] - 0.06f).coerceAtLeast(0f)
                    }
                }
                val iter = particles.listIterator()
                while (iter.hasNext()) {
                    val p = iter.next()
                    p.x += p.vx
                    p.y += p.vy
                    p.life -= 0.03f
                    if (p.life <= 0f) iter.remove()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF263238))
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val barWidth = size.width / 6f
                        event.changes.forEach { change ->
                            if (change.pressed) {
                                val barIdx = (change.position.x / barWidth).toInt().coerceIn(0, 5)
                                val prevBar = activePointersPerBar[change.id.value]
                                if (prevBar != barIdx) {
                                    activePointersPerBar[change.id.value] = barIdx
                                    barHitPulse[barIdx] = 1f
                                    soundEngine.playPentatonicNote(barIdx, isPiano = false)
                                    repeat(12) {
                                        val angle = Random.nextFloat() * 6.28f
                                        val speed = 4f + Random.nextFloat() * 10f
                                        particles.add(
                                            XyloParticle(
                                                x = change.position.x,
                                                y = change.position.y,
                                                vx = cos(angle) * speed,
                                                vy = sin(angle) * speed,
                                                color = Color.White
                                            )
                                        )
                                    }
                                }
                                change.consume()
                            } else {
                                activePointersPerBar.remove(change.id.value)
                            }
                        }
                        if (event.changes.none { it.pressed }) break
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val slotW = size.width / 6f
            val pad = 12f
            for (i in 0..5) {
                val pulse = barHitPulse[i]
                val heightFraction = 0.88f - (i * 0.045f)
                val barH = size.height * heightFraction
                val top = (size.height - barH) / 2f
                val shrink = pulse * 10f
                drawRoundRect(
                    color = barColors[i],
                    topLeft = Offset(i * slotW + pad + shrink, top + shrink),
                    size = Size(slotW - pad * 2 - shrink * 2, barH - shrink * 2),
                    cornerRadius = CornerRadius(32f, 32f)
                )
                // Friendly xylophone screw dots
                val cx = i * slotW + slotW / 2f
                drawCircle(Color.White.copy(alpha = 0.65f), 14f, Offset(cx, top + 44f))
                drawCircle(Color.White.copy(alpha = 0.65f), 14f, Offset(cx, top + barH - 44f))
            }

            particles.forEach { p ->
                drawCircle(
                    color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                    radius = 16f * p.life,
                    center = Offset(p.x, p.y)
                )
            }
        }

        ParentGateBackButton(onBackConfirmed = onBack)
    }
}
