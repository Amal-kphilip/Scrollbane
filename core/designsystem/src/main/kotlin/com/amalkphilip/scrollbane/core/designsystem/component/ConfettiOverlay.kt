package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbanePalette
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
)

@Composable
fun ConfettiOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
) {
    if (triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }
    val particles =
        remember(triggerKey) {
            val palette =
                listOf(
                    ScrollbanePalette.Primary,
                    ScrollbanePalette.Success,
                    ScrollbanePalette.StreakOrange,
                    ScrollbanePalette.XpGold,
                    ScrollbanePalette.HeaderBlueMid,
                )
            List(42) {
                ConfettiParticle(
                    angleRad = Random.nextFloat() * (2f * Math.PI.toFloat()),
                    speed = 240f + Random.nextFloat() * 520f,
                    radius = 5f + Random.nextFloat() * 6f,
                    color = palette[it % palette.size],
                )
            }
        }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1_100))
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val origin = Offset(size.width / 2f, size.height * 0.35f)
            val gravity = 650f * t * t
            val alpha = (1f - t).coerceIn(0f, 1f)

            particles.forEach { p ->
                val x = origin.x + cos(p.angleRad) * p.speed * t
                val y = origin.y + sin(p.angleRad) * p.speed * t + gravity
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.radius,
                    center = Offset(x, y),
                )
            }
        }
    }
}
