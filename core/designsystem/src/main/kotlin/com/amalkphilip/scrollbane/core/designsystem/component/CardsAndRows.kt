package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Composable
fun ScrollbaneCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(ScrollbaneRadii.Card),
                    ambientColor = colors.textPrimary.copy(alpha = 0.06f),
                    spotColor = colors.textPrimary.copy(alpha = 0.08f),
                )
                .clip(RoundedCornerShape(ScrollbaneRadii.Card))
                .background(colors.card)
                .padding(20.dp),
        content = content,
    )
}

@Composable
fun SessionCard(
    emoji: String,
    title: String,
    timeRange: String,
    xpReward: Int,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                .border(1.dp, colors.border, RoundedCornerShape(ScrollbaneRadii.InnerCard))
                .background(colors.card)
                .clickable(onClick = onMoreClick)
                .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(colors.innerCard)
                    .border(1.dp, colors.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = emoji, fontSize = 24.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = timeRange,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                )
                XpPill(xp = xpReward, prefix = "+")
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier =
                Modifier
                    .width(42.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(if (colors.isDark) colors.innerCard else Color(0xFFE4E6EB))
                    .clickable(role = Role.Button, onClick = onMoreClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreHoriz,
                contentDescription = "Options for $title",
                tint = colors.textPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun IdeaCard(
    emoji: String,
    title: String,
    timeRange: String,
    xpReward: Int,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val borderColor = colors.border
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                .clickable(onClick = onAddClick),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = borderColor,
                style =
                    Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
                    ),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            )
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(colors.innerCard)
                        .border(1.dp, colors.border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = emoji, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = timeRange,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                    XpPill(xp = xpReward, prefix = "+")
                }
            }
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add $title template",
                tint = colors.primary,
                modifier =
                    Modifier
                        .padding(end = 4.dp)
                        .size(26.dp),
            )
        }
    }
}

@Composable
fun RankRow(
    rank: Int,
    username: String,
    xp: Int,
    avatarColor: Color,
    isCurrentUser: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val rowBg =
        when {
            !isCurrentUser -> Color.Transparent
            colors.isDark -> colors.primaryContainer.copy(alpha = 0.65f)
            else -> Color(0xFFE3F0FF)
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(rowBg)
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .semantics {
                    contentDescription = "Rank $rank, $username, $xp XP"
                },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.width(34.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (rank) {
                1 -> Text(text = "🥇", fontSize = 20.sp)
                2 -> Text(text = "🥈", fontSize = 20.sp)
                3 -> Text(text = "🥉", fontSize = 20.sp)
                else ->
                    Text(
                        text = rank.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (rank <= 20) colors.success else colors.textSecondary,
                    )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier =
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = username.removePrefix("@").take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                color = Color(0xFF0B0B0F),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = username,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "$xp XP",
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, fontSize = 16.sp),
            color = colors.textSecondary,
        )
    }
}

@Composable
fun UsageBar(
    appName: String,
    durationText: String,
    fraction: Float,
    badgeColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                .background(colors.innerCard)
                .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = appName.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Text(
                    text = durationText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(ScrollbaneRadii.Pill))
                        .background(colors.border),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(ScrollbaneRadii.Pill))
                            .background(colors.primary),
                )
            }
        }
    }
}

@Composable
fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                .background(colors.innerCard)
                .clickable(onClick = onClick)
                .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (granted) colors.success.copy(alpha = 0.14f) else colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) colors.success else colors.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (granted) "$title granted" else "$title required",
            tint = if (granted) colors.success else colors.textSecondary,
        )
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(40.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SkeletonBox(modifier: Modifier = Modifier) {
    val colors = ScrollbaneTheme.colors
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(800),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "skeletonAlpha",
    )
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                .background(colors.innerCard.copy(alpha = alpha)),
    )
}
