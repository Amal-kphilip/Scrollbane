package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Composable
fun StatPill(
    icon: ImageVector,
    text: String,
    iconTint: Color,
    textColor: Color,
    backgroundColor: Color,
    contentDesc: String,
    modifier: Modifier = Modifier,
    bounceTrigger: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val scale by animateFloatAsState(
        targetValue = if (bounceTrigger) 1.12f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "statPillBounce",
    )

    Row(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(ScrollbaneRadii.Pill))
                .background(backgroundColor)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .semantics { contentDescription = contentDesc },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun StreakPill(
    streakDays: Int,
    modifier: Modifier = Modifier,
    bounceTrigger: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = ScrollbaneTheme.colors
    StatPill(
        icon = Icons.Rounded.LocalFireDepartment,
        text = streakDays.toString(),
        iconTint = colors.streakOrange,
        textColor = colors.streakOrange,
        backgroundColor = colors.streakBg,
        contentDesc = "Current streak $streakDays days",
        modifier = modifier,
        bounceTrigger = bounceTrigger,
        onClick = onClick,
    )
}

@Composable
fun XpPill(
    xp: Int,
    modifier: Modifier = Modifier,
    prefix: String = "",
    onClick: (() -> Unit)? = null,
) {
    val colors = ScrollbaneTheme.colors
    val animatedXp by animateIntAsState(
        targetValue = xp,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "xpRoll",
    )
    StatPill(
        icon = Icons.Rounded.Bolt,
        text = "$prefix$animatedXp XP",
        iconTint = colors.xpGold,
        textColor = colors.xpGold,
        backgroundColor = colors.xpBg,
        contentDesc = "$prefix$xp experience points",
        modifier = modifier,
        onClick = onClick,
    )
}
