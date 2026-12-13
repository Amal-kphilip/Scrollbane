package com.amalkphilip.scrollbane.core.designsystem.component

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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
    val totalWidth = (26 + (visible.size - 1).coerceAtLeast(0) * 15).dp

    Box(
        modifier = modifier.width(totalWidth),
        contentAlignment = Alignment.CenterStart,
    ) {
        visible.forEachIndexed { index, app ->
            Box(
                modifier =
                    Modifier
                        .offset(x = (index * 15).dp)
                        .size(26.dp)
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

@Composable
fun RealAppIconStack(
    packageNames: List<String>,
    modifier: Modifier = Modifier,
    iconSize: Dp = 26.dp,
    overlapStep: Dp = 15.dp,
) {
    val colors = ScrollbaneTheme.colors
    val visible = packageNames.take(3)
    if (visible.isEmpty()) {
        Box(
            modifier =
                modifier
                    .size(iconSize)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(16.dp),
            )
        }
        return
    }

    val totalWidth = iconSize + overlapStep * (visible.size - 1).coerceAtLeast(0)
    Box(
        modifier = modifier.width(totalWidth),
        contentAlignment = Alignment.CenterStart,
    ) {
        visible.forEachIndexed { index, pkg ->
            val bitmap = rememberPackageIconBitmap(pkg)
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier =
                        Modifier
                            .offset(x = overlapStep * index)
                            .size(iconSize)
                            .clip(CircleShape)
                            .border(1.5.dp, colors.innerCard, CircleShape),
                )
            } else {
                Box(
                    modifier =
                        Modifier
                            .offset(x = overlapStep * index)
                            .size(iconSize)
                            .clip(CircleShape)
                            .background(colors.primary)
                            .border(1.5.dp, colors.innerCard, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = pkg.substringAfterLast('.').take(1).uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
fun rememberPackageIconBitmap(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(packageName) {
        if (packageName.isBlank()) return@remember null
        runCatching {
            val d: Drawable = context.packageManager.getApplicationIcon(packageName)
            if (d is BitmapDrawable && d.bitmap != null) {
                d.bitmap.asImageBitmap()
            } else {
                val w = d.intrinsicWidth.takeIf { it > 0 } ?: 96
                val h = d.intrinsicHeight.takeIf { it > 0 } ?: 96
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val c = Canvas(bmp)
                d.setBounds(0, 0, c.width, c.height)
                d.draw(c)
                bmp.asImageBitmap()
            }
        }.getOrNull()
    }
}
