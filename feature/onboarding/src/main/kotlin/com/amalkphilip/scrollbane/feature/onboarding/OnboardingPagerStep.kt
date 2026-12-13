package com.amalkphilip.scrollbane.feature.onboarding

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

private val QuizHourChoices =
    listOf(
        "1–2 hours" to 2,
        "2–3 hours" to 3,
        "3–4 hours" to 4,
        "4–5 hours" to 5,
        "5–6 hours" to 6,
        "6–7 hours" to 7,
        "Over 7 hours" to 8,
    )

@Composable
fun OnboardingPagerStep(
    onContinueToPermissions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    var selectedHours by remember { mutableIntStateOf(5) }

    when (stepIndex) {
        0 -> {
            WelcomeSocialProofSlide(
                onNext = { stepIndex = 1 },
                onSkip = onContinueToPermissions,
                modifier = modifier,
            )
        }
        1 -> {
            GamificationPreviewSlide(
                onNext = { stepIndex = 2 },
                onSkip = onContinueToPermissions,
                modifier = modifier,
            )
        }
        2 -> {
            ScreenTimeQuizSlide(
                onBack = { stepIndex = 1 },
                onSelectHours = { hours ->
                    selectedHours = hours
                    stepIndex = 3
                },
                modifier = modifier,
            )
        }
        else -> {
            YearsReclaimedSlide(
                dailyHours = selectedHours,
                onBack = { stepIndex = 2 },
                onContinue = onContinueToPermissions,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun WelcomeSocialProofSlide(
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE3F2FF), Color(0xFFB7DCFF), Color(0xFF93CAFF)),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) {
                Text("Skip", color = Color(0xFF0B0B0F), fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.weight(0.5f))
        LaurelStatBadge(headline = "15 Hour", subtitle = "Weekly Screen Time\nReduction")
        Spacer(modifier = Modifier.height(22.dp))
        LaurelStatBadge(headline = "100% Private", subtitle = "On-Device Usage Engine")
        Spacer(modifier = Modifier.height(22.dp))
        LaurelStatBadge(headline = "⭐⭐⭐⭐⭐", subtitle = "\"Defeat the scroll.\"")
        Spacer(modifier = Modifier.weight(0.7f))
        Text(
            text = "Welcome to\nScrollbane!",
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF0B0B0F),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "More time to focus on what matters most",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF1F2937),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.weight(0.8f))
        BlackPillButton(text = "Get Started", onClick = onNext)
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun LaurelStatBadge(
    headline: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = "🌿", style = MaterialTheme.typography.headlineMedium)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = headline,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF0B0B0F),
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF1F2937),
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = "🌿",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.graphicsLayer { scaleX = -1f },
        )
    }
}

@Composable
private fun GamificationPreviewSlide(
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE3F2FF), Color(0xFFB7DCFF), Color(0xFF93CAFF)),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) {
                Text("Skip", color = Color(0xFF0B0B0F), fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "With Psychology\nand Gamification",
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF0B0B0F),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(26.dp))
        FloatingFeaturePill(
            text = "🔥  Streaks",
            tilt = 3f,
            modifier = Modifier.align(Alignment.End).padding(end = 20.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        FloatingFeaturePill(
            text = "🏆  Leaderboards",
            tilt = -3f,
            modifier = Modifier.align(Alignment.Start).padding(start = 12.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        FloatingFeaturePill(
            text = "🛡️  Beast Mode",
            tilt = 2f,
            modifier = Modifier.align(Alignment.End).padding(end = 10.dp),
        )
        Spacer(modifier = Modifier.weight(1f))
        PreviewFocusPhoneCard()
        Spacer(modifier = Modifier.weight(1f))
        BlackPillButton(text = "Continue", onClick = onNext)
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun FloatingFeaturePill(
    text: String,
    tilt: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .graphicsLayer { rotationZ = tilt }
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF0B0B0F),
        )
    }
}

@Composable
private fun PreviewFocusPhoneCard() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .border(3.dp, Color(0xFF1F2937), RoundedCornerShape(26.dp))
                .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Scrollbane",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF0A3DFF),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "🔥 5",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFF7A1A),
                )
                Text(
                    text = "⚡ 110 XP",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFE0A800),
                )
            }
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFEAFBE7))
                    .border(1.5.dp, Color(0xFF22B04B), RoundedCornerShape(18.dp))
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "😄  25m Screen Time",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF1B9E3E),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Stay focused today to earn +75 XP!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF2E5A36),
            )
        }
    }
}

@Composable
private fun ScreenTimeQuizSlide(
    onBack: () -> Unit,
    onSelectHours: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.card)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        QuizProgressBar(progress = 0.5f, onBack = onBack)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            Text(text = "📱", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "How much screen time do you average per day?",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuizHourChoices.forEach { (label, hours) ->
                    QuizOption3DCard(
                        label = label,
                        onClick = { onSelectHours(hours) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun QuizOption3DCard(
    label: String,
    onClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clickable(onClick = onClick),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .offset(y = 4.dp)
                    .clip(shape)
                    .background(colors.border),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(shape)
                    .background(colors.surface)
                    .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
            )
        }
    }
}

@Composable
private fun YearsReclaimedSlide(
    dailyHours: Int,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val lifetimeYears = ((dailyHours * 58) / 16).coerceAtLeast(5)
    val savedYears = (lifetimeYears * 0.65f).toInt().coerceAtLeast(3)

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.card)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuizProgressBar(progress = 1f, onBack = onBack)
        Spacer(modifier = Modifier.weight(0.8f))
        Text(text = "⚡", style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "At ${dailyHours}h/day, scrolling takes ~$lifetimeYears years of waking life.",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Scrollbane helps you win back $savedYears+ years",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = colors.primary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Let's enable your focus shields so distracting apps stay blocked.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.weight(1f))
        PrimaryButton3D(
            text = "Get Those Years Back!",
            onClick = onContinue,
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun QuizProgressBar(
    progress: Float,
    onBack: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = colors.textPrimary,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(colors.border),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(colors.textPrimary),
            )
        }
    }
}

@Composable
private fun BlackPillButton(
    text: String,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(CircleShape)
                .background(Color(0xFF0B0B0F))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
    }
}
