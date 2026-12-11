package com.amalkphilip.scrollbane.feature.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.EmptyState
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.RankRow
import com.amalkphilip.scrollbane.core.designsystem.component.SkeletonBox
import com.amalkphilip.scrollbane.core.designsystem.component.SunburstHeader
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.LeaderboardSnapshot
import com.amalkphilip.scrollbane.core.domain.model.LeagueTier

@Composable
fun LeaderboardRoute(
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LeaderboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LeaderboardScreen(
        state = state,
        onRefresh = viewModel::refresh,
        onOpenAuth = onOpenAuth,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeaderboardScreen(
    state: LeaderboardUiState,
    onRefresh: () -> Unit,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface),
    ) {
        SunburstHeader(modifier = Modifier.height(250.dp)) {
            LeagueSummaryCard(
                snapshot = state.snapshot,
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(colors.card),
        ) {
            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        repeat(6) {
                            SkeletonBox(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(58.dp),
                            )
                        }
                    }
                }
                state.snapshot.requiresSignIn -> {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        EmptyState(
                            icon = Icons.Rounded.EmojiEvents,
                            title = "Join Weekly Leagues",
                            subtitle = "Sign in to compete in 30-person cohorts and earn promotions every Monday.",
                        )
                        PrimaryButton3D(
                            text = "Sign In to Compete",
                            onClick = onOpenAuth,
                        )
                    }
                }
                state.snapshot.entries.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "Cohort Forming",
                        subtitle = "Complete a focus session to post your first weekly XP.",
                    )
                }
                else -> {
                    RankedCohortList(snapshot = state.snapshot)
                }
            }
        }
    }
}

@Composable
private fun LeagueSummaryCard(
    snapshot: LeaderboardSnapshot,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ScrollbaneRadii.Card))
                .background(colors.card)
                .border(2.dp, colors.sunburstStart, RoundedCornerShape(ScrollbaneRadii.Card))
                .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            LeagueTier.entries.forEach { tier ->
                val isCurrent = tier == snapshot.league
                val tint =
                    when {
                        !isCurrent -> colors.border
                        tier == LeagueTier.BRONZE -> Color(0xFFCD7F32)
                        tier == LeagueTier.SILVER -> Color(0xFF9E9E9E)
                        tier == LeagueTier.GOLD -> Color(0xFFFFB300)
                        tier == LeagueTier.SAPPHIRE -> Color(0xFF1E88E5)
                        else -> Color(0xFF7C4DFF)
                    }
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = tier.displayName,
                    tint = tint,
                    modifier = Modifier.size(if (isCurrent) 48.dp else 36.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = snapshot.league.displayName,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.sunburstStart,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Top 20 advance to the next league",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(colors.primaryContainer)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(
                text = "${snapshot.daysLeft} days left",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun RankedCohortList(snapshot: LeaderboardSnapshot) {
    val colors = ScrollbaneTheme.colors
    val listState = rememberLazyListState()
    val myIndex = snapshot.entries.indexOfFirst { it.isCurrentUser }

    LaunchedEffect(myIndex) {
        if (myIndex > 2) {
            listState.animateScrollToItem((myIndex - 1).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(snapshot.entries, key = { it.userId }) { entry ->
            val avatarColor =
                runCatching {
                    Color(android.graphics.Color.parseColor(entry.avatarColorHex))
                }.getOrDefault(colors.primaryContainer)

            RankRow(
                rank = entry.rank,
                username = entry.username,
                xp = entry.weeklyXp,
                avatarColor = avatarColor,
                isCurrentUser = entry.isCurrentUser,
            )

            if (entry.rank == 20) {
                ZoneDivider(label = "▲ Promotion Zone (Top 20)", color = colors.success)
            } else if (entry.rank == 25) {
                ZoneDivider(label = "▼ Demotion Zone", color = colors.danger)
            }
        }
    }
}

@Composable
private fun ZoneDivider(
    label: String,
    color: Color,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = color.copy(alpha = 0.4f))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = color.copy(alpha = 0.4f))
    }
}
