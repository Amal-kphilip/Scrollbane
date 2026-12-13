package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amalkphilip.scrollbane.core.designsystem.theme.DisplayFontFamily
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Composable
fun FlipClock(
    totalSeconds: Long,
    modifier: Modifier = Modifier,
) {
    val safeSeconds = totalSeconds.coerceAtLeast(0L)
    val hours = (safeSeconds / 3600L).toInt().coerceAtMost(99)
    val minutes = ((safeSeconds % 3600L) / 60L).toInt()
    val seconds = (safeSeconds % 60L).toInt()

    val hText = hours.toString().padStart(2, '0')
    val mText = minutes.toString().padStart(2, '0')
    val sText = seconds.toString().padStart(2, '0')
    val isZero = safeSeconds == 0L

    Row(
        modifier =
            modifier.semantics {
                contentDescription = "$hours hours $minutes minutes $seconds seconds"
            },
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
    ) {
        FlipUnit(value = hText, label = "Hours", isMuted = isZero)
        ClockColon(modifier = Modifier.padding(top = 26.dp))
        FlipUnit(value = mText, label = "Minutes", isMuted = isZero)
        ClockColon(modifier = Modifier.padding(top = 26.dp))
        FlipUnit(value = sText, label = "Seconds", isMuted = isZero)
    }
}

@Composable
private fun FlipUnit(
    value: String,
    label: String,
    isMuted: Boolean,
) {
    val colors = ScrollbaneTheme.colors
    val topFlapBg = if (colors.isDark) colors.innerCard else colors.innerCard.copy(alpha = 0.55f)
    val bottomFlapBg = colors.card
    val digitColor =
        if (isMuted) {
            colors.textSecondary.copy(alpha = 0.65f)
        } else {
            colors.textPrimary
        }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .width(84.dp)
                    .height(80.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(ScrollbaneRadii.FlipDigit),
                        ambientColor = colors.textPrimary.copy(alpha = 0.08f),
                        spotColor = colors.textPrimary.copy(alpha = 0.10f),
                    )
                    .clip(RoundedCornerShape(ScrollbaneRadii.FlipDigit))
                    .background(bottomFlapBg),
            contentAlignment = Alignment.Center,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.5f)
                            .background(topFlapBg),
                )
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(bottomFlapBg),
                )
            }

            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (slideInVertically { -it / 2 } + fadeIn()) togetherWith
                        (slideOutVertically { it / 2 } + fadeOut()) using
                        SizeTransform(clip = false)
                },
                label = "flipClockDigit",
            ) { target ->
                Text(
                    text = target,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 46.sp,
                    color = digitColor,
                    style =
                        MaterialTheme.typography.displayLarge.copy(
                            fontFeatureSettings = "tnum",
                        ),
                )
            }

            HorizontalDivider(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                thickness = 1.dp,
                color = colors.border.copy(alpha = 0.85f),
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun ClockColon(modifier: Modifier = Modifier) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colors.textSecondary.copy(alpha = 0.42f)),
        )
        Box(
            modifier =
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colors.textSecondary.copy(alpha = 0.42f)),
        )
    }
}
