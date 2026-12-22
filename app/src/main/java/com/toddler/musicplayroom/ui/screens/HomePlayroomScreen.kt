package com.toddler.musicplayroom.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.toddler.musicplayroom.ui.components.TomatoTimer

enum class PlayroomDestination {
    XYLOPHONE, DRUMS, SYNTH, PIANO
}

@Composable
fun HomePlayroomScreen(
    onSelectDestination: (PlayroomDestination) -> Unit
) {
    val transition = rememberInfiniteTransition(label = "cardBounce")
    val pulseA by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulseA"
    )
    val pulseB by transition.animateFloat(
        initialValue = 1.03f,
        targetValue = 0.97f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulseB"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF59D), Color(0xFFFFCC80))
                )
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TomatoTimer()

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            PlayroomCard(
                bgColor = Color(0xFFFF5252),
                accentColor = Color(0xFFFFEB3B),
                icon = Icons.Rounded.MusicNote,
                scaleAnim = pulseA,
                isXylophoneArt = true,
                onTouchDown = {
                    onSelectDestination(PlayroomDestination.XYLOPHONE)
                },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            PlayroomCard(
                bgColor = Color(0xFF4CAF50),
                accentColor = Color(0xFFFFF176),
                icon = Icons.Rounded.Pets,
                scaleAnim = pulseB,
                isXylophoneArt = false,
                onTouchDown = {
                    onSelectDestination(PlayroomDestination.DRUMS)
                },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            PlayroomCard(
                bgColor = Color(0xFF3F51B5),
                accentColor = Color(0xFF64FFDA),
                icon = Icons.Rounded.AutoAwesome,
                scaleAnim = pulseB,
                isXylophoneArt = false,
                onTouchDown = {
                    onSelectDestination(PlayroomDestination.SYNTH)
                },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            PlayroomCard(
                bgColor = Color(0xFFFF9800),
                accentColor = Color.White,
                icon = Icons.Rounded.Piano,
                scaleAnim = pulseA,
                isXylophoneArt = false,
                onTouchDown = {
                    onSelectDestination(PlayroomDestination.PIANO)
                },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun PlayroomCard(
    bgColor: Color,
    accentColor: Color,
    icon: ImageVector,
    scaleAnim: Float,
    isXylophoneArt: Boolean,
    onTouchDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scaleAnim)
            .shadow(10.dp, RoundedCornerShape(36.dp))
            .clip(RoundedCornerShape(36.dp))
            .background(bgColor)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onTouchDown()
                }
            }
    ) {
        if (isXylophoneArt) {
            Canvas(Modifier.size(130.dp)) {
                val colors = listOf(
                    Color(0xFFFFEB3B),
                    Color(0xFF4CAF50),
                    Color(0xFF29B6F6),
                    Color(0xFFAB47BC)
                )
                val barWidth = size.width / 5f

                colors.forEachIndexed { index, color ->
                    val heightRatio = 1f - index * 0.14f
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(
                            index * (barWidth * 1.25f),
                            size.height * (1f - heightRatio) / 2f
                        ),
                        size = Size(barWidth, size.height * heightRatio),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                }
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(120.dp)
            )
        }
    }
}
