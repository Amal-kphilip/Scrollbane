package com.amalkphilip.scrollbane.feature.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.amalkphilip.scrollbane.core.designsystem.component.LeagueTrophy3D
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.RankRow
import com.amalkphilip.scrollbane.core.designsystem.component.SkeletonBox
import com.amalkphilip.scrollbane.core.designsystem.component.SunburstHeader
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.LeaderboardSnapshot
import com.amalkphilip.scrollbane.core.domain.model.LeagueTier

private val PastelAvatarPalette =
    listOf(
        Color(0xFFF7B8A8),
        Color(0xFFFBE0B4),
        Color(0xFFFEF5A0),
        Color(0xFFA8E6CF),
        Color(0xFFA6C8FF),
        Color(0xFFD6C2F7),
        Color(0xFFF5B8E8),
    )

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
                .background(Color(0xFFFFCA68)),
    ) {
        SunburstHeader(modifier = Modifier.height(352.dp)) {
            LeagueSummaryCard(
                snapshot = state.snapshot,
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
            )
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(colors.card),
        ) {
            LeaderboardBody(
                state = state,
                onOpenAuth = onOpenAuth,
            )
        }
    }
}

@Composable
private fun LeaderboardBody(
    state: LeaderboardUiState,
    onOpenAuth: () -> Unit,
) {
    when {
        state.isLoading -> {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(6) {
                    SkeletonBox(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(60.dp),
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
                    subtitle = "Sign in to compete in 30-person cohorts and advance through leagues every week.",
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

@Composable
private fun LeagueSummaryCard(
    snapshot: LeaderboardSnapshot,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val cardShape =
        RoundedCornerShape(
            topStart = 34.dp,
            topEnd = 34.dp,
            bottomStart = 64.dp,
            bottomEnd = 64.dp,
        )

    Box(modifier = modifier.fillMaxWidth()) {
        // 3D sculpted amber-orange bottom lip
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .offset(y = 7.dp)
                    .clip(cardShape)
                    .background(Color(0xFFDF7A00)),
        )
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.card)
                    .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LeagueTrophyRow(currentTier = snapshot.league)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = snapshot.league.displayName,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFDF7A00),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Top 20 advance to the next league",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFDCEBFF))
                        .padding(horizontal = 18.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "${snapshot.daysLeft} days left",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary,
                )
            }
        }
    }
}

@Composable
private fun LeagueTrophyRow(currentTier: LeagueTier) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        LeagueTier.entries.forEach { tier ->
            val isCurrent = tier == currentTier
            val (cup, rim, base) = trophyColorsFor(tier = tier, unlocked = isCurrent)
            LeagueTrophy3D(
                cupColor = cup,
                innerRimColor = rim,
                pedestalColor = base,
                isHighlighted = isCurrent,
            )
        }
    }
}

private fun trophyColorsFor(
    tier: LeagueTier,
    unlocked: Boolean,
): Triple<Color, Color, Color> {
    if (!unlocked) {
        return Triple(Color(0xFFE0E3E8), Color(0xFFC2C7D0), Color(0xFFD5D9E0))
    }
    return when (tier) {
        LeagueTier.BRONZE -> Triple(Color(0xFFD97E22), Color(0xFF7A410B), Color(0xFFA7D4F5))
        LeagueTier.SILVER -> Triple(Color(0xFFB0B7C3), Color(0xFF6E7684), Color(0xFFA7D4F5))
        LeagueTier.GOLD -> Triple(Color(0xFFF5B400), Color(0xFF9E6B00), Color(0xFFA7D4F5))
        LeagueTier.SAPPHIRE -> Triple(Color(0xFF2196F3), Color(0xFF0D47A1), Color(0xFFA7D4F5))
        LeagueTier.DIAMOND -> Triple(Color(0xFF7C4DFF), Color(0xFF311B92), Color(0xFFA7D4F5))
    }
}

@Composable
private fun RankedCohortList(snapshot: LeaderboardSnapshot) {
    val listState = rememberLazyListState()
    val myIndex = snapshot.entries.indexOfFirst { it.isCurrentUser }

    LaunchedEffect(myIndex) {
        if (myIndex > 2) {
            listState.animateScrollToItem((myIndex - 1).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(snapshot.entries, key = { it.userId }) { entry ->
            val fallbackPastel = PastelAvatarPalette[(entry.rank - 1).mod(PastelAvatarPalette.size)]
            val avatarColor =
                runCatching {
                    val parsed = Color(android.graphics.Color.parseColor(entry.avatarColorHex))
                    if (entry.avatarColorHex.equals("#0A3DFF", ignoreCase = true)) fallbackPastel else parsed
                }.getOrDefault(fallbackPastel)

            RankRow(
                rank = entry.rank,
                username = entry.username,
                xp = entry.weeklyXp,
                avatarColor = avatarColor,
                isCurrentUser = entry.isCurrentUser,
            )

            if (entry.rank == 20) {
                ZonePillDivider(
                    label = "▲    Promotion Zone    ▲",
                    containerColor = Color(0xFFECF8EE),
                    contentColor = Color(0xFF22B04B),
                )
            } else if (entry.rank == 25 && snapshot.league != LeagueTier.BRONZE) {
                ZonePillDivider(
                    label = "▼    Demotion Zone    ▼",
                    containerColor = Color(0xFFFDEEEE),
                    contentColor = Color(0xFFEB4D3D),
                )
            }
        }
    }
}

@Composable
private fun ZonePillDivider(
    label: String,
    containerColor: Color,
    contentColor: Color,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(containerColor)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
            )
        }
    }
}
