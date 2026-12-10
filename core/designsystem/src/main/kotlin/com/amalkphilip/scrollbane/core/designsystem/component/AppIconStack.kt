package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Immutable
data class AppBadgeVisual(
    val label: String,
    val color: Color,
)

@Composable
fun AppIconStack(
    apps: List<AppBadgeVisual>,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val visible = apps.take(3)
    val totalWidth = (24 + (visible.size - 1).coerceAtLeast(0) * 14).dp

    Box(
        modifier = modifier.width(totalWidth),
        contentAlignment = Alignment.CenterStart,
    ) {
        visible.forEachIndexed { index, app ->
            Box(
                modifier =
                    Modifier
                        .offset(x = (index * 14).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(app.color)
                        .border(1.5.dp, colors.card, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                    color = Color.White,
                )
            }
        }
    }
}
