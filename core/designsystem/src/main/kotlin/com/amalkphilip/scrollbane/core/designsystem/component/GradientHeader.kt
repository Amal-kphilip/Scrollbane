package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
fun CurvedSkyBackdrop(
    height: Dp = 320.dp,
    curveDepth: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height),
    ) {
        val w = size.width
        val h = size.height
        val curvePx = curveDepth.toPx()
        val path =
            Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h - curvePx)
                quadraticTo(w * 0.5f, h + curvePx * 0.65f, 0f, h - curvePx)
                close()
            }
        drawPath(
            path = path,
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
    }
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
            val radius = maxOf(size.width, size.height) * 1.45f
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
