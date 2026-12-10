package com.amalkphilip.scrollbane.feature.onboarding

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val highlight: String,
)

private val onboardingPages =
    listOf(
        OnboardingPage(
            icon = Icons.Rounded.Shield,
            title = "Defeat the scroll.",
            description = "Block distracting apps with one tap and reclaim hours of deep focus every day.",
            highlight = "Reliable even when killed",
        ),
        OnboardingPage(
            icon = Icons.Rounded.Timer,
            title = "Mindful App Intentions",
            description = "Cap how many times you open social apps per day and how long each visit lasts.",
            highlight = "+5 XP per respected app",
        ),
        OnboardingPage(
            icon = Icons.Rounded.CalendarMonth,
            title = "Automated Schedules",
            description = "Set Night Mode, Deep Work, or Workout blocks that run automatically every week.",
            highlight = "Overnight & Beast Mode ready",
        ),
        OnboardingPage(
            icon = Icons.Rounded.Bolt,
            title = "Earn XP & Climb Leagues",
            description = "Build streaks, beat your daily record, and compete in weekly 30-person leagues.",
            highlight = "Bronze to Diamond tiers",
        ),
        OnboardingPage(
            icon = Icons.Rounded.Lock,
            title = "Private by Design",
            description = "App usage stats never leave your phone. Only aggregate focus durations sync.",
            highlight = "Zero tracking, zero ads",
        ),
    )

@Composable
fun OnboardingPagerStep(
    onContinueToPermissions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface)
                .navigationBarsPadding(),
    ) {
        GradientHeader(modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onContinueToPermissions) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                ) { pageIndex ->
                    val page = onboardingPages[pageIndex]
                    OnboardingSlide(page = page)
                }

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    repeat(onboardingPages.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier =
                                Modifier
                                    .padding(horizontal = 4.dp)
                                    .height(8.dp)
                                    .width(if (active) 24.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) Color.White else Color.White.copy(alpha = 0.4f),
                                    ),
                        )
                    }
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
        ) {
            val isLast = pagerState.currentPage == onboardingPages.lastIndex
            PrimaryButton3D(
                text = if (isLast) "Set Up Permissions" else "Next",
                onClick = {
                    if (isLast) {
                        onContinueToPermissions()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun OnboardingSlide(page: OnboardingPage) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = page.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(52.dp),
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        ScrollbaneCard {
            Text(
                text = page.title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier =
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(CircleShape)
                        .background(colors.primaryContainer)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = page.highlight,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
        }
    }
}
