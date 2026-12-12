package com.amalkphilip.scrollbane.core.designsystem.catalog

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.component.AppBadgeVisual
import com.amalkphilip.scrollbane.core.designsystem.component.AppIconStack
import com.amalkphilip.scrollbane.core.designsystem.component.EmptyState
import com.amalkphilip.scrollbane.core.designsystem.component.FlipClock
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.IdeaCard
import com.amalkphilip.scrollbane.core.designsystem.component.PermissionRow
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.RankRow
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.component.SegmentedToggle
import com.amalkphilip.scrollbane.core.designsystem.component.SessionCard
import com.amalkphilip.scrollbane.core.designsystem.component.SkeletonBox
import com.amalkphilip.scrollbane.core.designsystem.component.Stepper
import com.amalkphilip.scrollbane.core.designsystem.component.StreakPill
import com.amalkphilip.scrollbane.core.designsystem.component.SunburstHeader
import com.amalkphilip.scrollbane.core.designsystem.component.UsageBar
import com.amalkphilip.scrollbane.core.designsystem.component.WeekArcCarousel
import com.amalkphilip.scrollbane.core.designsystem.component.WeekDayItem
import com.amalkphilip.scrollbane.core.designsystem.component.XpPill
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Composable
fun DesignSystemCatalogScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    var clockSeconds by remember { mutableLongStateOf(7 * 3600L) }
    var stepperValue by remember { mutableIntStateOf(60) }
    var segmentedIndex by remember { mutableIntStateOf(1) }
    var streakCount by remember { mutableIntStateOf(2) }
    var xpCount by remember { mutableIntStateOf(105) }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
    ) {
        CatalogHeader(
            streakCount = streakCount,
            xpCount = xpCount,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
        )

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CatalogClockCard(
                clockSeconds = clockSeconds,
                stepperValue = stepperValue,
                onBlockNow = {
                    clockSeconds += 63L
                    xpCount += 10
                    streakCount += 1
                },
            )
            CatalogControlsCard(
                segmentedIndex = segmentedIndex,
                onSelectSegment = { segmentedIndex = it },
                stepperValue = stepperValue,
                onDecrement = { stepperValue = (stepperValue - 15).coerceAtLeast(15) },
                onIncrement = { stepperValue = (stepperValue + 15).coerceAtMost(720) },
            )
            CatalogSchedulesCard()
            CatalogLeaderboardCard(xpCount = xpCount)
            CatalogPermissionsCard()
        }
    }
}

@Composable
private fun CatalogHeader(
    streakCount: Int,
    xpCount: Int,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    val weekDays =
        remember {
            listOf(
                WeekDayItem("Tue", "08", isToday = false, isFuture = false, goalMet = true),
                WeekDayItem("Wed", "09", isToday = false, isFuture = false, goalMet = true),
                WeekDayItem("Thu", "10", isToday = true, isFuture = false, goalMet = false),
                WeekDayItem("Fri", "11", isToday = false, isFuture = true, goalMet = false),
                WeekDayItem("Sat", "12", isToday = false, isFuture = true, goalMet = false),
            )
        }

    GradientHeader {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "S",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                    }
                    Text(
                        text = "Design System",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StreakPill(streakDays = streakCount)
                    XpPill(xp = xpCount)
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = Color.White,
                        )
                    }
                }
            }

            WeekArcCarousel(days = weekDays, onDayClick = {})
        }
    }
}

@Composable
private fun CatalogClockCard(
    clockSeconds: Long,
    stepperValue: Int,
    onBlockNow: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Time Blocked today",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(colors.primaryContainer)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = "Your daily record: 7h 0m 0s",
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        FlipClock(
            totalSeconds = clockSeconds,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(colors.innerCard)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppIconStack(
                    apps =
                        listOf(
                            AppBadgeVisual("T", Color(0xFFE53935)),
                            AppBadgeVisual("I", Color(0xFFD81B60)),
                            AppBadgeVisual("O", Color(0xFFFB8C00)),
                        ),
                )
                Text(
                    text = "Specific apps +4",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary,
                )
            }
            Text(
                text = "${stepperValue}m",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primary,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        PrimaryButton3D(
            text = "Block Now (+15m Clock)",
            leadingIcon = Icons.Rounded.PlayArrow,
            onClick = onBlockNow,
        )
    }
}

@Composable
private fun CatalogControlsCard(
    segmentedIndex: Int,
    onSelectSegment: (Int) -> Unit,
    stepperValue: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Controls & Steppers",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedToggle(
            options = listOf("All Apps", "Specific Apps"),
            selectedIndex = segmentedIndex,
            onSelect = onSelectSegment,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Stepper(
            valueText = "${stepperValue}m",
            onDecrement = onDecrement,
            onIncrement = onIncrement,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Stepper(
            valueText = "5 min",
            compact = true,
            onDecrement = {},
            onIncrement = {},
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun CatalogSchedulesCard() {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Schedules & Templates",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(12.dp))
        SessionCard(
            emoji = "🌙",
            title = "Night Mode",
            timeRange = "10:00 PM - 5:00 AM",
            xpReward = 100,
            onMoreClick = {},
        )
        Spacer(modifier = Modifier.height(10.dp))
        IdeaCard(
            emoji = "🧘",
            title = "Daily Meditation",
            timeRange = "9:00 AM - 9:20 AM",
            xpReward = 6,
            onAddClick = {},
        )
    }
}

@Composable
private fun CatalogLeaderboardCard(xpCount: Int) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Leaderboard & Screen Time",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        SunburstHeader(
            modifier =
                Modifier
                    .height(92.dp)
                    .clip(MaterialTheme.shapes.medium),
        ) {
            Text(
                text = "Bronze League • 4 days left",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        RankRow(
            rank = 1,
            username = "karen blake",
            xp = 283,
            avatarColor = Color(0xFFB2EBF2),
            isCurrentUser = false,
        )
        RankRow(
            rank = 4,
            username = "amal",
            xp = xpCount,
            avatarColor = Color(0xFFFFCCBC),
            isCurrentUser = true,
        )
        Spacer(modifier = Modifier.height(10.dp))
        UsageBar(
            appName = "YouTube",
            durationText = "47m",
            fraction = 0.85f,
            badgeColor = Color(0xFFE53935),
        )
    }
}

@Composable
private fun CatalogPermissionsCard() {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Permissions, Empty & Skeleton",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        PermissionRow(
            icon = Icons.Rounded.AccessibilityNew,
            title = "Accessibility Service",
            subtitle = "Detects blocked apps immediately",
            granted = true,
            onClick = {},
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRow(
            icon = Icons.Rounded.BatterySaver,
            title = "Battery Optimization",
            subtitle = "Keeps blocker active in background",
            granted = false,
            onClick = {},
        )
        Spacer(modifier = Modifier.height(12.dp))
        SkeletonBox(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(40.dp),
        )
        EmptyState(
            icon = Icons.Rounded.Shield,
            title = "Defeat the scroll.",
            subtitle = "Phase 1 Design System Catalog ready.",
        )
    }
}
