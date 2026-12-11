package com.amalkphilip.scrollbane.feature.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.AppBadgeVisual
import com.amalkphilip.scrollbane.core.designsystem.component.AppIconStack
import com.amalkphilip.scrollbane.core.designsystem.component.ConfettiOverlay
import com.amalkphilip.scrollbane.core.designsystem.component.FlipClock
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.component.StreakPill
import com.amalkphilip.scrollbane.core.designsystem.component.WeekArcCarousel
import com.amalkphilip.scrollbane.core.designsystem.component.XpPill
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.AppIntention
import com.amalkphilip.scrollbane.core.domain.model.BlockMode

@Composable
fun HomeRoute(
    onOpenAppPicker: () -> Unit,
    onOpenBackgroundSettings: () -> Unit,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showModeSheet by remember { mutableStateOf(false) }
    var showDurationSheet by remember { mutableStateOf(false) }
    var showAddIntentionSheet by remember { mutableStateOf(false) }
    var showEndFrictionSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }

    HomeScreen(
        state = state,
        onProfileClick = { showProfileSheet = true },
        onModeClick = { showModeSheet = true },
        onDurationClick = { showDurationSheet = true },
        onBlockNowClick = {
            if (state.activeSession == null) {
                viewModel.startFocusSession()
            } else if (state.activeSession?.strict == false) {
                showEndFrictionSheet = true
            }
        },
        onAddIntentionClick = { showAddIntentionSheet = true },
        modifier = modifier,
    )

    if (showModeSheet) {
        BlockModeSheet(
            currentMode = state.preferences.blockMode,
            blockedCount = state.preferences.blockedPackages.size,
            onSelectMode = viewModel::setBlockMode,
            onOpenAppPicker = {
                showModeSheet = false
                onOpenAppPicker()
            },
            onDismiss = { showModeSheet = false },
        )
    }

    if (showDurationSheet) {
        DurationSheet(
            initialMinutes = state.preferences.defaultDurationMinutes,
            initialBeastMode = state.preferences.beastModeEnabled,
            onConfirm = { mins, beast ->
                viewModel.setDurationAndBeast(mins, beast)
                showDurationSheet = false
            },
            onDismiss = { showDurationSheet = false },
        )
    }

    if (showAddIntentionSheet) {
        AddIntentionSheet(
            installedApps = state.installedApps,
            onSave = { pkg, label, opens, mins ->
                viewModel.saveIntention(pkg, label, opens, mins)
                showAddIntentionSheet = false
            },
            onDismiss = { showAddIntentionSheet = false },
        )
    }

    if (showEndFrictionSheet) {
        EndSessionFrictionSheet(
            onConfirmEnd = {
                viewModel.confirmEndSessionEarly()
                showEndFrictionSheet = false
            },
            onDismiss = { showEndFrictionSheet = false },
        )
    }

    if (showProfileSheet) {
        ProfileSheet(
            username = state.username,
            isSignedIn = state.isSignedIn,
            onOpenBackgroundSettings = {
                showProfileSheet = false
                onOpenBackgroundSettings()
            },
            onGetHelp = { showProfileSheet = false },
            onUpdateUsername = viewModel::updateUsername,
            onSignIn = {
                showProfileSheet = false
                onOpenAuth()
            },
            onSignOut = {
                showProfileSheet = false
                viewModel.signOut()
            },
            onDeleteAccount = {
                showProfileSheet = false
                viewModel.deleteAccount()
            },
            onDismiss = { showProfileSheet = false },
        )
    }
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    onProfileClick: () -> Unit,
    onModeClick: () -> Unit,
    onDurationClick: () -> Unit,
    onBlockNowClick: () -> Unit,
    onAddIntentionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    val haptic = LocalHapticFeedback.current
    var prevXp by remember { mutableIntStateOf(state.stats.totalXp) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var streakBounce by remember { mutableStateOf(false) }

    LaunchedEffect(state.stats.totalXp) {
        if (state.stats.totalXp > prevXp && prevXp > 0) {
            confettiTrigger += 1
            streakBounce = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        prevXp = state.stats.totalXp
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(colors.surface)
                    .verticalScroll(rememberScrollState()),
        ) {
            GradientHeader {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .clickable(onClick = onProfileClick),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Open profile",
                                tint = Color.White,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StreakPill(streakDays = state.stats.streakDays, bounceTrigger = streakBounce)
                            XpPill(xp = state.stats.totalXp)
                        }
                    }

                    WeekArcCarousel(
                        days = state.weekDays,
                        onDayClick = {},
                    )
                }
            }

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TimeBlockedCard(
                    state = state,
                    onModeClick = onModeClick,
                    onDurationClick = onDurationClick,
                    onBlockNowClick = onBlockNowClick,
                )

                AppIntentionsCard(
                    intentions = state.intentions,
                    onAddClick = onAddIntentionClick,
                )
            }
        }

        ConfettiOverlay(triggerKey = confettiTrigger)
    }
}

@Composable
private fun TimeBlockedCard(
    state: HomeUiState,
    onModeClick: () -> Unit,
    onDurationClick: () -> Unit,
    onBlockNowClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val isRunning = state.activeSession != null
    val isBeast = state.activeSession?.strict == true

    ScrollbaneCard {
        Text(
            text = if (isRunning) "Focusing now" else "Time Blocked today",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .semantics { heading() },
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
                text = "Your daily record: ${formatHms(state.stats.bestDayMs / 1000L)}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        FlipClock(
            totalSeconds = state.displayClockSeconds,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(18.dp))

        ModeAndDurationRow(
            state = state,
            isRunning = isRunning,
            onModeClick = onModeClick,
            onDurationClick = onDurationClick,
        )

        Spacer(modifier = Modifier.height(16.dp))
        PrimaryButton3D(
            text =
                when {
                    !isRunning -> "Block Now"
                    isBeast -> "Beast Mode Active"
                    else -> "End session"
                },
            leadingIcon = if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
            enabled = !isBeast,
            containerColor = if (isRunning && !isBeast) colors.danger else null,
            edgeColor = if (isRunning && !isBeast) colors.danger.copy(alpha = 0.75f) else null,
            onClick = onBlockNowClick,
        )
    }
}

@Composable
private fun ModeAndDurationRow(
    state: HomeUiState,
    isRunning: Boolean,
    onModeClick: () -> Unit,
    onDurationClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val modeText =
            if (state.preferences.blockMode == BlockMode.ALL_APPS) {
                "All apps"
            } else {
                val count = state.preferences.blockedPackages.size
                if (count > 3) "Specific apps +${count - 3}" else "Specific apps ($count)"
            }
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(colors.innerCard)
                    .clickable(enabled = !isRunning, onClick = onModeClick)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconStack(
                apps =
                    listOf(
                        AppBadgeVisual("T", Color(0xFFE53935)),
                        AppBadgeVisual("I", Color(0xFFD81B60)),
                        AppBadgeVisual("O", Color(0xFFFB8C00)),
                    ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = modeText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }

        Row(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(colors.innerCard)
                    .clickable(enabled = !isRunning, onClick = onDurationClick)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = formatDurationLabel(state.preferences.defaultDurationMinutes),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppIntentionsCard(
    intentions: List<AppIntention>,
    onAddClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "App Intentions",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh intentions",
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Box(
                modifier =
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                        .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add App Intention",
                    tint = Color.White,
                )
            }
        }

        if (intentions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                intentions.forEach { intention ->
                    IntentionTile(intention = intention)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                    .border(1.dp, colors.border, RoundedCornerShape(ScrollbaneRadii.InnerCard))
                    .clickable(onClick = onAddClick)
                    .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Add App Intention",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun IntentionTile(intention: AppIntention) {
    val colors = ScrollbaneTheme.colors
    val iconBitmap = rememberAppIcon(intention.packageName)

    Column(
        modifier =
            Modifier
                .width(104.dp)
                .clip(RoundedCornerShape(ScrollbaneRadii.Tile))
                .border(1.dp, colors.border, RoundedCornerShape(ScrollbaneRadii.Tile))
                .background(colors.card)
                .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = intention.appLabel,
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp)),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = intention.appLabel.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primary,
                )
            }
        }
        Text(
            text = intention.appLabel,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "${intention.opensToday}/${intention.maxOpensPerDay}",
            style = MaterialTheme.typography.labelLarge,
            color = if (intention.isExhausted) colors.danger else colors.textSecondary,
        )
    }
}

@Composable
private fun rememberAppIcon(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(packageName) {
        runCatching {
            val d: Drawable = context.packageManager.getApplicationIcon(packageName)
            if (d is BitmapDrawable && d.bitmap != null) {
                d.bitmap.asImageBitmap()
            } else {
                val w = d.intrinsicWidth.takeIf { it > 0 } ?: 96
                val h = d.intrinsicHeight.takeIf { it > 0 } ?: 96
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val c = Canvas(bmp)
                d.setBounds(0, 0, c.width, c.height)
                d.draw(c)
                bmp.asImageBitmap()
            }
        }.getOrNull()
    }
}

private fun formatHms(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return "${h}h ${m}m ${s}s"
}
