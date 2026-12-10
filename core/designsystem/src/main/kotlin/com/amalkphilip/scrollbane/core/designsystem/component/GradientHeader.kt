package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GradientHeader(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    colors.headerGradientStart,
                                    colors.headerGradientMid,
                                    colors.headerGradientEnd,
                                ),
                        ),
                )
                .statusBarsPadding(),
        content = content,
    )
}

@Composable
fun SunburstHeader(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors = listOf(colors.sunburstStart, colors.sunburstEnd),
                        ),
                ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height * 0.45f)
            val radius = maxOf(size.width, size.height) * 1.4f
            val rayCount = 24
            val stepAngle = (2.0 * Math.PI) / rayCount
            for (i in 0 until rayCount step 2) {
                val a1 = i * stepAngle
                val a2 = (i + 1) * stepAngle
                val path =
                    Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(
                            center.x + (radius * cos(a1)).toFloat(),
                            center.y + (radius * sin(a1)).toFloat(),
                        )
                        lineTo(
                            center.x + (radius * cos(a2)).toFloat(),
                            center.y + (radius * sin(a2)).toFloat(),
                        )
                        close()
                    }
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.14f),
                )
            }
        }
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            content = content,
        )
    }
}
