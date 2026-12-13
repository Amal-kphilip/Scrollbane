package com.amalkphilip.scrollbane.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.Scrollbane3DBadge
import com.amalkphilip.scrollbane.core.designsystem.component.SkyCloudsCardContainer
import com.amalkphilip.scrollbane.core.designsystem.theme.DisplayFontFamily
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.gamification.XpCalculator
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession

@Composable
internal fun BlockingCountdownCard(
    secondsRemaining: Int,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SkyCloudsCardContainer(
        modifier =
            modifier
                .fillMaxWidth()
                .height(530.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(36.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Blocking apps in",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1E293B),
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = secondsRemaining.toString(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 96.sp,
                    color = Color(0xFF0B0B0F),
                )
            }
            Row(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onCancel)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color(0xFF0A3DFF),
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF0A3DFF),
                )
            }
        }
    }
}

@Composable
internal fun ActiveFocusSessionCard(
    session: ActiveSession,
    remainingSeconds: Long,
    onOpenBlockList: () -> Unit,
    onGiveUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val plannedSec = (session.plannedMs / 1000L).coerceAtLeast(1L)
    val elapsedFraction = (1f - (remainingSeconds.toFloat() / plannedSec.toFloat())).coerceIn(0.04f, 1f)
    val plannedMin = (session.plannedMs / 60_000L).toInt().coerceAtLeast(15)
    val sessionXp = XpCalculator.calculateSessionXp(plannedMin, completed = true, beastMode = session.strict)

    SkyCloudsCardContainer(
        modifier =
            modifier
                .fillMaxWidth()
                .height(548.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Scrollbane3DBadge(darkSlateStyle = false, size = 104.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Staying Focused",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF0B0B0F),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                            .clickable(enabled = !session.strict, onClick = onOpenBlockList)
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (session.strict) "Beast Mode Lock" else "Block List",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF0B0B0F),
                    )
                    if (!session.strict) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF0B0B0F),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = formatActiveCountdown(remainingSeconds),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    color = Color(0xFF0B0B0F),
                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                )

                Spacer(modifier = Modifier.height(16.dp))
                ActiveXpProgressBar(progress = elapsedFraction, xpReward = sessionXp)
            }

            if (!session.strict) {
                PrimaryButton3D(
                    text = "Give Up",
                    leadingIcon = Icons.Rounded.Stop,
                    containerColor = Color(0xFFEB4D3D),
                    edgeColor = Color(0xFFF6C2BD),
                    onClick = onGiveUpClick,
                )
            } else {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color(0xFFFEE2E2))
                            .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Beast Mode Active • Cannot End Early",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFB91C1C),
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveXpProgressBar(
    progress: Float,
    xpReward: Int,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFFCF6DF))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1E4B3)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(progress)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE0A800)),
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = Color(0xFFD49A00),
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "+ $xpReward XP",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFD49A00),
            )
        }
    }
}

@Composable
internal fun StreakDetailModal(
    streakDays: Int,
    onAddIntention: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val bg = if (colors.isDark) Color(0xFF141D38) else Color(0xFFDDE6FF)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(bg)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = colors.textPrimary,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LargeFlameIllustration()
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = if (streakDays > 0) "$streakDays Day Streak!" else "Build your streak",
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "By adding an App Intention",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                    color = colors.textPrimary.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 28.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(if (colors.isDark) colors.card else Color(0xFFE7E6DF))
                            .clickable(onClick = onAddIntention)
                            .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "+ Add App Intention",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Pick an app, set your daily limit, and maintain your streak!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary.copy(alpha = 0.80f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LargeFlameIllustration() {
    Canvas(modifier = Modifier.size(132.dp)) {
        val w = size.width
        val h = size.height
        val flame =
            Path().apply {
                moveTo(w * 0.50f, h * 0.94f)
                cubicTo(w * 0.18f, h * 0.94f, w * 0.10f, h * 0.56f, w * 0.34f, h * 0.25f)
                lineTo(w * 0.44f, h * 0.36f)
                lineTo(w * 0.54f, h * 0.08f)
                cubicTo(w * 0.84f, h * 0.28f, w * 0.92f, h * 0.64f, w * 0.72f, h * 0.86f)
                cubicTo(w * 0.65f, h * 0.92f, w * 0.58f, h * 0.94f, w * 0.50f, h * 0.94f)
                close()
            }
        drawPath(path = flame, color = Color(0xFFFF7A00))
        val smileArc =
            Path().apply {
                moveTo(w * 0.52f, h * 0.78f)
                quadraticTo(w * 0.66f, h * 0.76f, w * 0.69f, h * 0.60f)
            }
        drawPath(
            path = smileArc,
            color = Color(0xFFDDE6FF),
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round),
        )
    }
}

@Composable
internal fun XpDetailModal(
    totalXp: Int,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val bg = if (colors.isDark) Color(0xFF211E10) else Color(0xFFFEFCE8)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(bg)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = colors.textPrimary,
                )
            }

            Spacer(modifier = Modifier.weight(0.38f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(84.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "$totalXp XP",
                        style = MaterialTheme.typography.displayLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "This Week",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF7C88FA))
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Earn XP by blocking distracting apps with Scrollbane Sessions",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(0.62f))
        }
    }
}

private fun formatActiveCountdown(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return if (h > 0L) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
