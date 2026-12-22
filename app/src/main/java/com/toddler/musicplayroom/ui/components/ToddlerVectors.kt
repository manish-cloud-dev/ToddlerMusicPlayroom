package com.toddler.musicplayroom.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.toddler.musicplayroom.audio.AnimalType

@Composable
fun CuteAnimalFace(animal: AnimalType, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.36f

        when (animal) {
            AnimalType.LION -> {
                drawCircle(Color(0xFFE65100), radius = r * 1.28f, center = Offset(cx, cy))
                drawCircle(Color(0xFFFFB74D), radius = r, center = Offset(cx, cy))
                drawCircle(Color(0xFF5D4037), radius = r * 0.16f, center = Offset(cx, cy + r * 0.1f))
            }
            AnimalType.FROG -> {
                drawCircle(Color(0xFF4CAF50), radius = r * 0.38f, center = Offset(cx - r * 0.55f, cy - r * 0.8f))
                drawCircle(Color(0xFF4CAF50), radius = r * 0.38f, center = Offset(cx + r * 0.55f, cy - r * 0.8f))
                drawOval(Color(0xFF66BB6A), topLeft = Offset(cx - r * 1.15f, cy - r * 0.8f), size = Size(r * 2.3f, r * 1.75f))
                drawArc(Color(0xFF1B5E20), 15f, 150f, false, Offset(cx - r * 0.65f, cy - r * 0.1f), Size(r * 1.3f, r * 0.7f), style = Stroke(8f, cap = StrokeCap.Round))
            }
            AnimalType.DUCK -> {
                drawCircle(Color(0xFFFFEE58), radius = r, center = Offset(cx, cy))
                drawOval(Color(0xFFFF9800), topLeft = Offset(cx - r * 0.45f, cy + r * 0.05f), size = Size(r * 0.9f, r * 0.52f))
            }
            AnimalType.COW -> {
                drawOval(Color(0xFFF5F5F5), topLeft = Offset(cx - r * 1.05f, cy - r * 0.95f), size = Size(r * 2.1f, r * 1.9f))
                drawCircle(Color(0xFF424242), radius = r * 0.35f, center = Offset(cx - r * 0.55f, cy - r * 0.45f))
                drawOval(Color(0xFFF48FB1), topLeft = Offset(cx - r * 0.7f, cy + r * 0.1f), size = Size(r * 1.4f, r * 0.75f))
            }
            AnimalType.MONKEY -> {
                drawCircle(Color(0xFF8D6E63), radius = r * 0.38f, center = Offset(cx - r * 1.05f, cy))
                drawCircle(Color(0xFF8D6E63), radius = r * 0.38f, center = Offset(cx + r * 1.05f, cy))
                drawCircle(Color(0xFF6D4C41), radius = r, center = Offset(cx, cy))
                drawOval(Color(0xFFFFCCBC), topLeft = Offset(cx - r * 0.68f, cy - r * 0.1f), size = Size(r * 1.36f, r * 0.9f))
            }
            AnimalType.BIRD -> {
                drawCircle(Color(0xFF29B6F6), radius = r, center = Offset(cx, cy))
                val beak = Path().apply {
                    moveTo(cx - r * 0.25f, cy + r * 0.1f)
                    lineTo(cx + r * 0.25f, cy + r * 0.1f)
                    lineTo(cx, cy + r * 0.55f)
                    close()
                }
                drawPath(beak, Color(0xFFFFCA28))
            }
        }
        // Big cheerful eyes for every animal
        val eyeY = if (animal == AnimalType.FROG) cy - r * 0.78f else cy - r * 0.25f
        val eyeOffsetX = if (animal == AnimalType.FROG) r * 0.55f else r * 0.38f
        drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx - eyeOffsetX, eyeY))
        drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx + eyeOffsetX, eyeY))
        drawCircle(Color(0xFF212121), radius = r * 0.11f, center = Offset(cx - eyeOffsetX, eyeY))
        drawCircle(Color(0xFF212121), radius = r * 0.11f, center = Offset(cx + eyeOffsetX, eyeY))
    }
}
