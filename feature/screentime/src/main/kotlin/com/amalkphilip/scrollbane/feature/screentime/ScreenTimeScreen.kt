package com.amalkphilip.scrollbane.feature.screentime

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.CurvedSkyBackdrop
import com.amalkphilip.scrollbane.core.designsystem.component.EmptyState
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.component.SkeletonBox
import com.amalkphilip.scrollbane.core.designsystem.component.rememberPackageIconBitmap
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.AppUsageEntry
import com.amalkphilip.scrollbane.core.domain.model.DailyScreenTimeSummary
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ScreenTimeRoute(
    modifier: Modifier = Modifier,
    viewModel: ScreenTimeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    ScreenTimeScreen(
        state = state,
        onSelectDate = viewModel::selectDate,
        onGrantUsageAccess = viewModel::requestUsageAccess,
        modifier = modifier,
    )
}

@Composable
private fun ScreenTimeScreen(
    state: ScreenTimeUiState,
    onSelectDate: (LocalDate) -> Unit,
    onGrantUsageAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CurvedSkyBackdrop(height = 310.dp, curveDepth = 42.dp)
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 80.dp, start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!state.hasUsageAccess) {
                        ScrollbaneCard {
                            EmptyState(
                                icon = Icons.Rounded.QueryStats,
                                title = "Usage Access Needed",
                                subtitle = "Grant Usage Access so Scrollbane can compute accurate daily screen time.",
                            )
                            PrimaryButton3D(
                                text = "Grant Usage Access",
                                onClick = onGrantUsageAccess,
                            )
                        }
                    } else {
                        ScrollbaneCard {
                            Spacer(modifier = Modifier.height(6.dp))
                            ScreenTimeRing(
                                totalMs = state.daily.totalMs,
                                label =
                                    if (state.selectedDate == LocalDate.now()) {
                                        "today"
                                    } else {
                                        state.selectedDate.dayOfWeek.getDisplayName(
                                            TextStyle.SHORT,
                                            Locale.getDefault(),
                                        )
                                    },
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            )
                            if (state.weekly.size > 1) {
                                Spacer(modifier = Modifier.height(18.dp))
                                WeeklyDayStrip(
                                    weekly = state.weekly,
                                    selectedDate = state.selectedDate,
                                    onSelectDate = onSelectDate,
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Apps",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            AppUsageListSection(state = state)
                        }
                    }
                }
            }
        }

        // Sticky top header matching BePresent
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    colors.headerGradientStart,
                                    colors.headerGradientMid.copy(alpha = 0.96f),
                                    Color.Transparent,
                                ),
                        ),
                    ).statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = "Screen Time",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
    }
}

@Composable
private fun ScreenTimeRing(
    totalMs: Long,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val targetFraction = (totalMs / (6 * 3600_000f)).coerceIn(0.01f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = (targetFraction * 360f).coerceAtLeast(2f),
        animationSpec = spring(dampingRatio = 0.8f),
        label = "screenTimeRing",
    )

    Box(
        modifier = modifier.size(182.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 17.dp.toPx()
            drawArc(
                color = Color(0xFFE6E8EC),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = colors.primary,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatDurationShort(totalMs),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun WeeklyDayStrip(
    weekly: List<DailyScreenTimeSummary>,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val maxMs = weekly.maxOfOrNull { it.totalMs }?.coerceAtLeast(1L) ?: 1L

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(78.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        weekly.forEach { day ->
            val selected = day.date == selectedDate
            val ratio = (day.totalMs.toFloat() / maxMs.toFloat()).coerceIn(0.08f, 1f)
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectDate(day.date) }
                        .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(
                    modifier =
                        Modifier
                            .width(14.dp)
                            .height((42 * ratio).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) colors.primary else colors.primaryContainer),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = day.date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                    color = if (selected) colors.primary else colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun AppUsageListSection(state: ScreenTimeUiState) {
    when {
        state.isLoading -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(5) {
                    SkeletonBox(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(66.dp),
                    )
                }
            }
        }
        state.daily.apps.isEmpty() -> {
            EmptyState(
                icon = Icons.Rounded.HourglassEmpty,
                title = "No usage recorded",
                subtitle = "No foreground app activity for this day.",
            )
        }
        else -> {
            val maxAppMs =
                state.daily.apps
                    .first()
                    .durationMs
                    .coerceAtLeast(1L)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.daily.apps.forEach { entry ->
                    AppScreenTimeRow(
                        entry = entry,
                        fraction = entry.durationMs.toFloat() / maxAppMs.toFloat(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppScreenTimeRow(
    entry: AppUsageEntry,
    fraction: Float,
) {
    val colors = ScrollbaneTheme.colors
    val iconBitmap = rememberPackageIconBitmap(entry.packageName)

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.innerCard)
                .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = entry.appLabel,
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape),
                )
            } else {
                Text(
                    text = entry.appLabel.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary,
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = entry.appLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.textPrimary,
                )
                Text(
                    text = formatDurationShort(entry.durationMs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            Spacer(modifier = Modifier.height(9.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(ScrollbaneRadii.Pill))
                        .background(colors.border.copy(alpha = 0.55f)),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(fraction.coerceIn(0.05f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(ScrollbaneRadii.Pill))
                            .background(colors.primary),
                )
            }
        }
    }
}

private fun formatDurationShort(ms: Long): String {
    val totalMin = (ms / 60_000L).coerceAtLeast(0L)
    val h = totalMin / 60L
    val m = totalMin % 60L
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
