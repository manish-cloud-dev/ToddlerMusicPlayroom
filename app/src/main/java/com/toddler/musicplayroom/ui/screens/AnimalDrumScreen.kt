package com.toddler.musicplayroom.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.toddler.musicplayroom.audio.AnimalType
import com.toddler.musicplayroom.audio.SoundEngine
import com.toddler.musicplayroom.ui.components.CuteAnimalFace
import com.toddler.musicplayroom.ui.components.ParentGateBackButton
import kotlinx.coroutines.delay

@Composable
fun AnimalDrumScreen(
    soundEngine: SoundEngine,
    onBack: () -> Unit
) {
    val animals = remember { AnimalType.entries }
    val cardColors = remember {
        listOf(
            Color(0xFFFFB74D), Color(0xFF81C784), Color(0xFFFFF176),
            Color(0xFF90CAF9), Color(0xFFCE93D8), Color(0xFF80DEEA)
        )
    }

    val activePointers = remember { mutableStateMapOf<Long, Int>() }
    val bounceTriggers = remember { mutableStateListOf(false, false, false, false, false, false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E1))
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val cellW = size.width / 3f
                        val cellH = size.height / 2f

                        event.changes.forEach { change ->
                            if (change.pressed) {
                                val col = (change.position.x / cellW).toInt().coerceIn(0, 2)
                                val row = (change.position.y / cellH).toInt().coerceIn(0, 1)
                                val padIndex = row * 3 + col
                                val prevPad = activePointers[change.id.value]

                                if (prevPad == null) {
                                    activePointers[change.id.value] = padIndex
                                    bounceTriggers[padIndex] = true
                                    soundEngine.playAnimalSound(animals[padIndex])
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    for (col in 0..2) {
                        val idx = row * 3 + col
                        val isBouncing = bounceTriggers[idx]
                        LaunchedEffect(isBouncing) {
                            if (isBouncing) {
                                delay(220)
                                bounceTriggers[idx] = false
                            }
                        }
                        val scale by animateFloatAsState(
                            targetValue = if (isBouncing) 1.12f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "animalBounce"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .scale(scale)
                                .shadow(8.dp, RoundedCornerShape(32.dp))
                                .clip(RoundedCornerShape(32.dp))
                                .background(cardColors[idx])
                        ) {
                            CuteAnimalFace(
                                animal = animals[idx],
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            )
                        }
                    }
                }
            }
        }

        ParentGateBackButton(onBackConfirmed = onBack)
    }
}
