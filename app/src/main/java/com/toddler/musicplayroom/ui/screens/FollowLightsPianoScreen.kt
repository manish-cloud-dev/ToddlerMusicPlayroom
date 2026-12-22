package com.toddler.musicplayroom.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.toddler.musicplayroom.audio.SoundEngine
import com.toddler.musicplayroom.ui.components.ParentGateBackButton
import kotlin.math.cos
import kotlin.math.sin

private data class ToddlerSong(
    val icon: ImageVector,
    val badgeColor: Color,
    val notes: List<Int> // 0=C4, 1=D4, 2=E4, 3=G4, 4=A4, 5=C5
)

@Composable
fun FollowLightsPianoScreen(
    soundEngine: SoundEngine,
    onBack: () -> Unit
) {
    val songs = remember {
        listOf(
            ToddlerSong(
                icon = Icons.Rounded.Star,
                badgeColor = Color(0xFFFFCA28),
                notes = listOf(
                    0, 0, 3, 3, 4, 4, 3, 2, 2, 1, 1, 0,
                    3, 3, 2, 2, 1, 3, 3, 2, 2, 1,
                    0, 0, 3, 3, 4, 4, 3, 2, 2, 1, 1, 0
                )
            ),
            ToddlerSong(
                icon = Icons.Rounded.Pets, // Mary Had a Little Lamb
                badgeColor = Color(0xFF66BB6A),
                notes = listOf(
                    2, 1, 0, 1, 2, 2, 2, 1, 1, 1, 2, 3, 3,
                    2, 1, 0, 1, 2, 2, 2, 2, 1, 1, 2, 1, 0
                )
            ),
            ToddlerSong(
                icon = Icons.Rounded.DirectionsBoat, // Row Row Row Your Boat
                badgeColor = Color(0xFF29B6F6),
                notes = listOf(
                    0, 0, 0, 1, 2, 2, 1, 2, 3, 4,
                    5, 5, 5, 3, 3, 3, 2, 2, 2, 0, 0, 0,
                    4, 3, 2, 1, 0
                )
            )
        )
    }

    val dotColors = remember {
        listOf(
            Color(0xFFFF5252), Color(0xFFFF9800), Color(0xFFFFEB3B),
            Color(0xFF4CAF50), Color(0xFF29B6F6), Color(0xFFAB47BC)
        )
    }

    var selectedSongIdx by remember { mutableIntStateOf(0) }
    var songStep by remember { mutableIntStateOf(0) }
    val currentSong = songs[selectedSongIdx]
    val targetKey = currentSong.notes[songStep % currentSong.notes.size]

    val keyPressDepth = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f) }
    val activePointers = remember { mutableStateMapOf<Long, Int>() }

    val pulseTransition = rememberInfiniteTransition(label = "pianoStar")
    val starScale by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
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
            .background(Color(0xFF3E2723)) // Warm wooden upright piano body
            .pointerInput(selectedSongIdx) {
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

                                    val notes = songs[selectedSongIdx].notes
                                    if (keyIdx == notes[songStep % notes.size]) {
                                        songStep = (songStep + 1) % notes.size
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
            val topRailH = 96.dp.toPx()
            val keyW = size.width / 6f
            val gap = 6f

            // Red felt strip above piano keys
            drawRect(
                color = Color(0xFFB71C1C),
                topLeft = Offset(0f, topRailH - 14f),
                size = Size(size.width, 14f)
            )

            // 1. Draw 6 crisp white ivory piano keys
            for (i in 0..5) {
                val isTarget = (i == targetKey)
                val pressShift = keyPressDepth[i] * 14f
                val left = i * keyW + gap
                val width = keyW - gap * 2
                val top = topRailH + pressShift
                val height = size.height - topRailH - 16f - pressShift

                // Key shadow base
                drawRoundRect(
                    color = Color(0xFFBDBDBD),
                    topLeft = Offset(left, top + 8f),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                // White key surface (soft warm tint when highlighted)
                drawRoundRect(
                    color = if (isTarget) Color(0xFFFFFDE7) else Color(0xFFFAFAFA),
                    topLeft = Offset(left, top),
                    size = Size(width, height - 8f),
                    cornerRadius = CornerRadius(16f, 16f)
                )

                val cx = i * keyW + keyW / 2f
                val targetY = size.height * 0.74f

                if (isTarget) {
                    drawCircle(
                        color = dotColors[i].copy(alpha = 0.35f),
                        radius = 64f * starScale,
                        center = Offset(cx, targetY)
                    )
                    val starPath = createStarPath(cx, targetY, 42f * starScale, 20f * starScale)
                    drawPath(starPath, dotColors[i])
                } else {
                    drawCircle(
                        color = dotColors[i],
                        radius = 22f,
                        center = Offset(cx, targetY)
                    )
                }
            }

            // 2. Draw decorative black piano sharps between C-D (0-1), D-E (1-2), and G-A (3-4)
            val blackKeyBoundaries = listOf(1, 2, 4)
            val blackW = keyW * 0.44f
            val blackH = (size.height - topRailH) * 0.48f

            blackKeyBoundaries.forEach { boundary ->
                val bx = boundary * keyW - blackW / 2f
                drawRoundRect(
                    color = Color(0xFF1C1C1C),
                    topLeft = Offset(bx, topRailH),
                    size = Size(blackW, blackH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color(0xFF424242),
                    topLeft = Offset(bx + 6f, topRailH + 6f),
                    size = Size(blackW - 12f, blackH - 22f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }

        // Top-left 1.0s Parent Gate Home Button
        ParentGateBackButton(
            onBackConfirmed = onBack,
            modifier = Modifier.align(Alignment.TopStart)
        )

        // Top-right Icon-Only Multi-Song Selector
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            songs.forEachIndexed { idx, song ->
                val isSelected = idx == selectedSongIdx
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) song.badgeColor else Color.White.copy(alpha = 0.2f))
                        .then(
                            if (isSelected) Modifier.border(3.dp, Color.White, CircleShape)
                            else Modifier
                        )
                        .pointerInput(idx) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                selectedSongIdx = idx
                                songStep = 0
                            }
                        }
                ) {
                    Icon(
                        imageVector = song.icon,
                        contentDescription = null,
                        tint = if (isSelected) Color(0xFF212121) else Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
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
