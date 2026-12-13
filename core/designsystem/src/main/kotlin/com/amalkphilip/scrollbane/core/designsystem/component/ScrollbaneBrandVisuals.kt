package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii

@Composable
fun Scrollbane3DBadge(
    darkSlateStyle: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    val corner = size * 0.26f
    val shape = RoundedCornerShape(corner)
    val lipColor = if (darkSlateStyle) Color(0xFF05070E) else Color(0xFF1E88F5)
    val faceBrush =
        if (darkSlateStyle) {
            Brush.linearGradient(
                colors = listOf(Color(0xFF535769), Color(0xFF3E4252)),
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFF6EC3FF), Color(0xFF2B8DFF)),
            )
        }

    Box(
        modifier =
            modifier
                .size(size + 8.dp)
                .graphicsLayer { rotationZ = -12f },
        contentAlignment = Alignment.Center,
    ) {
        // 3D extruded shadow block
        Box(
            modifier =
                Modifier
                    .offset(x = 3.dp, y = 6.dp)
                    .size(size)
                    .clip(shape)
                    .background(lipColor),
        )
        // Main glossy squircle face with Scrollbane shield-and-flame emblem
        Box(
            modifier =
                Modifier
                    .size(size)
                    .clip(shape)
                    .background(faceBrush)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (darkSlateStyle) 0.16f else 0.48f),
                        shape = shape,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            ScrollbaneShieldEmblem(modifier = Modifier.size(size * 0.62f))
        }
    }
}

@Composable
fun ScrollbaneShieldEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val shieldPath =
            Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.86f, h * 0.22f)
                lineTo(w * 0.82f, h * 0.56f)
                cubicTo(w * 0.79f, h * 0.74f, w * 0.65f, h * 0.86f, w * 0.50f, h * 0.94f)
                cubicTo(w * 0.35f, h * 0.86f, w * 0.21f, h * 0.74f, w * 0.18f, h * 0.56f)
                lineTo(w * 0.14f, h * 0.22f)
                close()
            }
        drawPath(
            path = shieldPath,
            color = Color.White.copy(alpha = 0.20f),
        )
        drawPath(
            path = shieldPath,
            color = Color.White,
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round),
        )

        val flamePath =
            Path().apply {
                moveTo(w * 0.50f, h * 0.68f)
                cubicTo(w * 0.35f, h * 0.66f, w * 0.31f, h * 0.49f, w * 0.40f, h * 0.37f)
                cubicTo(w * 0.45f, h * 0.30f, w * 0.50f, h * 0.25f, w * 0.49f, h * 0.18f)
                cubicTo(w * 0.60f, h * 0.25f, w * 0.66f, h * 0.37f, w * 0.62f, h * 0.49f)
                cubicTo(w * 0.66f, h * 0.47f, w * 0.68f, h * 0.56f, w * 0.61f, h * 0.64f)
                cubicTo(w * 0.58f, h * 0.67f, w * 0.54f, h * 0.68f, w * 0.50f, h * 0.68f)
                close()
            }
        drawPath(
            path = flamePath,
            brush =
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFC928), Color(0xFFFF6D00)),
                ),
        )
    }
}

@Composable
fun SkyCloudsCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(ScrollbaneRadii.Card)
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                Color(0xFF288CFF),
                                Color(0xFF7EC5FF),
                                Color(0xFFDDF1FF),
                                Color(0xFFFFFFFF),
                            ),
                    ),
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.85f), shape),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            // Back soft cloud layer
            val backCloud = Color.White.copy(alpha = 0.28f)
            drawCircle(color = backCloud, radius = w * 0.28f, center = Offset(w * 0.18f, h * 0.42f))
            drawCircle(color = backCloud, radius = w * 0.24f, center = Offset(w * 0.46f, h * 0.48f))
            drawCircle(color = backCloud, radius = w * 0.30f, center = Offset(w * 0.86f, h * 0.40f))

            // Mid cloud layer
            val midCloud = Color.White.copy(alpha = 0.58f)
            drawCircle(color = midCloud, radius = w * 0.26f, center = Offset(w * 0.08f, h * 0.56f))
            drawCircle(color = midCloud, radius = w * 0.22f, center = Offset(w * 0.34f, h * 0.60f))
            drawCircle(color = midCloud, radius = w * 0.24f, center = Offset(w * 0.72f, h * 0.57f))
            drawCircle(color = midCloud, radius = w * 0.30f, center = Offset(w * 0.96f, h * 0.52f))

            // Foreground pure white cloud bank
            drawCircle(color = Color.White, radius = w * 0.32f, center = Offset(w * 0.06f, h * 0.69f))
            drawCircle(color = Color.White, radius = w * 0.26f, center = Offset(w * 0.36f, h * 0.74f))
            drawCircle(color = Color.White, radius = w * 0.28f, center = Offset(w * 0.68f, h * 0.73f))
            drawCircle(color = Color.White, radius = w * 0.34f, center = Offset(w * 0.96f, h * 0.66f))
            drawRect(
                color = Color.White,
                topLeft = Offset(0f, h * 0.70f),
                size = Size(w, h * 0.30f),
            )
        }
        content()
    }
}

@Composable
fun LeagueTrophy3D(
    cupColor: Color,
    innerRimColor: Color,
    pedestalColor: Color,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val trophySize = if (isHighlighted) 66.dp else 52.dp
    Canvas(modifier = modifier.size(trophySize)) {
        val w = size.width
        val h = size.height

        // Pedestal base (2-tier 3D disc)
        drawOval(
            color = pedestalColor.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.16f, h * 0.78f),
            size = Size(w * 0.68f, h * 0.19f),
        )
        drawOval(
            color = pedestalColor,
            topLeft = Offset(w * 0.20f, h * 0.74f),
            size = Size(w * 0.60f, h * 0.17f),
        )

        // Handles (left & right rounded loops)
        val handleStroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        drawRoundRect(
            color = cupColor,
            topLeft = Offset(w * 0.09f, h * 0.22f),
            size = Size(w * 0.22f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = handleStroke,
        )
        drawRoundRect(
            color = cupColor,
            topLeft = Offset(w * 0.69f, h * 0.22f),
            size = Size(w * 0.22f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = handleStroke,
        )

        // Stem & collar
        drawRoundRect(
            color = cupColor,
            topLeft = Offset(w * 0.42f, h * 0.54f),
            size = Size(w * 0.16f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        drawOval(
            color = cupColor,
            topLeft = Offset(w * 0.30f, h * 0.71f),
            size = Size(w * 0.40f, h * 0.11f),
        )

        // Cup bowl
        val bowl =
            Path().apply {
                moveTo(w * 0.20f, h * 0.16f)
                lineTo(w * 0.80f, h * 0.16f)
                cubicTo(w * 0.78f, h * 0.45f, w * 0.64f, h * 0.58f, w * 0.50f, h * 0.58f)
                cubicTo(w * 0.36f, h * 0.58f, w * 0.22f, h * 0.45f, w * 0.20f, h * 0.16f)
                close()
            }
        drawPath(path = bowl, color = cupColor)

        // Subtle specular highlight on left side of bowl
        val highlight =
            Path().apply {
                moveTo(w * 0.26f, h * 0.22f)
                lineTo(w * 0.35f, h * 0.22f)
                cubicTo(w * 0.35f, h * 0.40f, w * 0.40f, h * 0.49f, w * 0.44f, h * 0.52f)
                cubicTo(w * 0.34f, h * 0.48f, w * 0.27f, h * 0.37f, w * 0.26f, h * 0.22f)
                close()
            }
        drawPath(path = highlight, color = Color.White.copy(alpha = 0.22f))

        // Top oval opening
        drawOval(
            color = cupColor,
            topLeft = Offset(w * 0.19f, h * 0.09f),
            size = Size(w * 0.62f, h * 0.15f),
        )
        drawOval(
            color = innerRimColor,
            topLeft = Offset(w * 0.24f, h * 0.115f),
            size = Size(w * 0.52f, h * 0.10f),
        )
    }
}
