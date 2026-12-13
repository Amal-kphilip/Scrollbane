package com.amalkphilip.scrollbane.feature.home

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.amalkphilip.scrollbane.core.designsystem.component.ConfettiOverlay
import com.amalkphilip.scrollbane.core.designsystem.component.CurvedSkyBackdrop
import com.amalkphilip.scrollbane.core.designsystem.component.FlipClock
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.RealAppIconStack
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.component.SelectAppsBottomSheet
import com.amalkphilip.scrollbane.core.designsystem.component.SelectableAppOption
import com.amalkphilip.scrollbane.core.designsystem.component.StreakPill
import com.amalkphilip.scrollbane.core.designsystem.component.WeekArcCarousel
import com.amalkphilip.scrollbane.core.designsystem.component.XpPill
import com.amalkphilip.scrollbane.core.designsystem.component.rememberPackageIconBitmap
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.AppIntention
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import kotlinx.coroutines.delay

@Suppress("UnusedParameter")
@Composable
fun HomeRoute(
    onOpenAppPicker: () -> Unit,
    onOpenBackgroundSettings: () -> Unit,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showModeSheet by remember { mutableStateOf(false) }
    var showSelectAppsSheet by remember { mutableStateOf(false) }
    var showDurationSheet by remember { mutableStateOf(false) }
    var showIntentionSheet by remember { mutableStateOf(false) }
    var editingIntention by remember { mutableStateOf<AppIntention?>(null) }
    var showEndFrictionSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showBackgroundAccessSheet by remember { mutableStateOf(false) }
    var showStreakModal by remember { mutableStateOf(false) }
    var showXpModal by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(countdownSeconds) {
        if (countdownSeconds > 0) {
            delay(1_000L)
            if (countdownSeconds == 1) {
                countdownSeconds = 0
                viewModel.startFocusSession()
            } else {
                countdownSeconds -= 1
            }
        }
    }

    HomeScreen(
        state = state,
        countdownSeconds = countdownSeconds,
        onProfileClick = { showProfileSheet = true },
        onStreakClick = { showStreakModal = true },
        onXpClick = { showXpModal = true },
        onModeClick = { showModeSheet = true },
        onDurationClick = { showDurationSheet = true },
        onBlockNowClick = { countdownSeconds = 3 },
        onCancelCountdown = { countdownSeconds = 0 },
        onOpenActiveBlockList = { showSelectAppsSheet = true },
        onGiveUpClick = { showEndFrictionSheet = true },
        onReloadIntentions = viewModel::refreshInstalledApps,
        onAddIntentionClick = {
            editingIntention = null
            showIntentionSheet = true
        },
        onEditIntentionClick = { intention ->
            editingIntention = intention
            showIntentionSheet = true
        },
        modifier = modifier,
    )

    HomeOverlaySheets(
        state = state,
        viewModel = viewModel,
        showModeSheet = showModeSheet,
        onDismissMode = { showModeSheet = false },
        onOpenSelectApps = {
            showModeSheet = false
            showSelectAppsSheet = true
        },
        showSelectAppsSheet = showSelectAppsSheet,
        onDismissSelectApps = { showSelectAppsSheet = false },
        showDurationSheet = showDurationSheet,
        onDismissDuration = { showDurationSheet = false },
        showIntentionSheet = showIntentionSheet,
        editingIntention = editingIntention,
        onDismissIntention = {
            showIntentionSheet = false
            editingIntention = null
        },
        showEndFrictionSheet = showEndFrictionSheet,
        onDismissEndFriction = { showEndFrictionSheet = false },
        showProfileSheet = showProfileSheet,
        onDismissProfile = { showProfileSheet = false },
        onShowBackgroundAccess = {
            showProfileSheet = false
            showBackgroundAccessSheet = true
        },
        onSendHelpEmail = {
            showProfileSheet = false
            runCatching {
                val emailIntent =
                    Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:amalkphilip.work@gmail.com?subject=Scrollbane%20Feedback")
                    }
                context.startActivity(Intent.createChooser(emailIntent, "Send feedback"))
            }
        },
        onOpenAuth = {
            showProfileSheet = false
            onOpenAuth()
        },
        showBackgroundAccessSheet = showBackgroundAccessSheet,
        onDismissBackgroundAccess = { showBackgroundAccessSheet = false },
        onOpenFullOemGuide = {
            showBackgroundAccessSheet = false
            onOpenBackgroundSettings()
        },
    )

    if (showStreakModal) {
        StreakDetailModal(
            streakDays = state.stats.streakDays,
            onAddIntention = {
                showStreakModal = false
                editingIntention = null
                showIntentionSheet = true
            },
            onDismiss = { showStreakModal = false },
        )
    }

    if (showXpModal) {
        XpDetailModal(
            totalXp = state.stats.totalXp,
            onDismiss = { showXpModal = false },
        )
    }
}

@Suppress("LongParameterList")
@Composable
private fun HomeOverlaySheets(
    state: HomeUiState,
    viewModel: HomeViewModel,
    showModeSheet: Boolean,
    onDismissMode: () -> Unit,
    onOpenSelectApps: () -> Unit,
    showSelectAppsSheet: Boolean,
    onDismissSelectApps: () -> Unit,
    showDurationSheet: Boolean,
    onDismissDuration: () -> Unit,
    showIntentionSheet: Boolean,
    editingIntention: AppIntention?,
    onDismissIntention: () -> Unit,
    showEndFrictionSheet: Boolean,
    onDismissEndFriction: () -> Unit,
    showProfileSheet: Boolean,
    onDismissProfile: () -> Unit,
    onShowBackgroundAccess: () -> Unit,
    onSendHelpEmail: () -> Unit,
    onOpenAuth: () -> Unit,
    showBackgroundAccessSheet: Boolean,
    onDismissBackgroundAccess: () -> Unit,
    onOpenFullOemGuide: () -> Unit,
) {
    val isAllApps = state.preferences.blockMode == BlockMode.ALL_APPS

    if (showModeSheet) {
        BlockModeSheet(
            currentMode = state.preferences.blockMode,
            appCount =
                if (isAllApps) {
                    state.preferences.allowedPackages.size
                } else {
                    state.preferences.blockedPackages.size
                },
            onSelectMode = viewModel::setBlockMode,
            onOpenAppPicker = onOpenSelectApps,
            onDismiss = onDismissMode,
        )
    }

    if (showSelectAppsSheet) {
        val selected = if (isAllApps) state.preferences.allowedPackages else state.preferences.blockedPackages
        SelectAppsBottomSheet(
            apps = state.installedApps.map { SelectableAppOption(it.packageName, it.label) },
            selectedPackages = selected,
            singleSelection = false,
            onTogglePackage = { pkg ->
                val next = if (pkg in selected) selected - pkg else selected + pkg
                if (isAllApps) viewModel.setAllowedPackages(next) else viewModel.setBlockedPackages(next)
            },
            onDone = onDismissSelectApps,
            onDismiss = onDismissSelectApps,
        )
    }

    if (showDurationSheet) {
        DurationSheet(
            initialMinutes = state.preferences.defaultDurationMinutes,
            initialBeastMode = state.preferences.beastModeEnabled,
            onConfirm = { mins, beast ->
                viewModel.setDurationAndBeast(mins, beast)
                onDismissDuration()
            },
            onDismiss = onDismissDuration,
        )
    }

    if (showIntentionSheet) {
        AddIntentionSheet(
            installedApps = state.installedApps,
            editingIntention = editingIntention,
            onSave = { pkg, label, opens, mins ->
                viewModel.saveIntention(pkg, label, opens, mins)
                onDismissIntention()
            },
            onDelete = { pkg ->
                viewModel.deleteIntention(pkg)
                onDismissIntention()
            },
            onDismiss = onDismissIntention,
        )
    }

    if (showEndFrictionSheet) {
        EndSessionFrictionSheet(
            onConfirmEnd = {
                viewModel.confirmEndSessionEarly()
                onDismissEndFriction()
            },
            onDismiss = onDismissEndFriction,
        )
    }

    if (showProfileSheet) {
        ProfileSheet(
            username = state.username,
            isSignedIn = state.isSignedIn,
            onOpenBackgroundSettings = onShowBackgroundAccess,
            onGetHelp = onSendHelpEmail,
            onUpdateUsername = viewModel::updateUsername,
            onSignIn = onOpenAuth,
            onSignOut = {
                onDismissProfile()
                viewModel.signOut()
            },
            onDeleteAccount = {
                onDismissProfile()
                viewModel.deleteAccount()
            },
            onDismiss = onDismissProfile,
        )
    }

    if (showBackgroundAccessSheet) {
        BackgroundAccessSheet(
            onOpenOemGuide = onOpenFullOemGuide,
            onDismiss = onDismissBackgroundAccess,
        )
    }
}

@Suppress("LongParameterList")
@Composable
private fun HomeScreen(
    state: HomeUiState,
    countdownSeconds: Int,
    onProfileClick: () -> Unit,
    onStreakClick: () -> Unit,
    onXpClick: () -> Unit,
    onModeClick: () -> Unit,
    onDurationClick: () -> Unit,
    onBlockNowClick: () -> Unit,
    onCancelCountdown: () -> Unit,
    onOpenActiveBlockList: () -> Unit,
    onGiveUpClick: () -> Unit,
    onReloadIntentions: () -> Unit,
    onAddIntentionClick: () -> Unit,
    onEditIntentionClick: (AppIntention) -> Unit,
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

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            StickyHomeTopBar(
                streakDays = state.stats.streakDays,
                totalXp = state.stats.totalXp,
                streakBounce = streakBounce,
                onProfileClick = onProfileClick,
                onStreakClick = onStreakClick,
                onXpClick = onXpClick,
            )

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
            ) {
                CurvedSkyBackdrop(height = 248.dp, curveDepth = 42.dp)

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                ) {
                    val activeSession = state.activeSession
                    when {
                        countdownSeconds > 0 -> {
                            BlockingCountdownCard(
                                secondsRemaining = countdownSeconds,
                                onCancel = onCancelCountdown,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }

                        activeSession != null -> {
                            ActiveFocusSessionCard(
                                session = activeSession,
                                remainingSeconds = state.sessionRemainingSeconds,
                                onOpenBlockList = onOpenActiveBlockList,
                                onGiveUpClick = onGiveUpClick,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }

                        else -> {
                            WeekArcCarousel(
                                days = state.weekDays,
                                onDayClick = {},
                            )

                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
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
                                    onReloadClick = onReloadIntentions,
                                    onAddClick = onAddIntentionClick,
                                    onIntentionClick = onEditIntentionClick,
                                )
                            }
                        }
                    }
                }
            }
        }

        ConfettiOverlay(triggerKey = confettiTrigger)
    }
}

@Composable
private fun StickyHomeTopBar(
    streakDays: Int,
    totalXp: Int,
    streakBounce: Boolean,
    onProfileClick: () -> Unit,
    onStreakClick: () -> Unit,
    onXpClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(colors.headerGradientStart, colors.headerGradientStart.copy(alpha = 0.94f)),
                    ),
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .minimumInteractiveComponentSize()
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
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
            StreakPill(
                streakDays = streakDays,
                bounceTrigger = streakBounce,
                onClick = onStreakClick,
            )
            XpPill(
                xp = totalXp,
                onClick = onXpClick,
            )
        }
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
    val hasRecord = state.stats.bestDayMs > 0L

    ScrollbaneCard {
        Text(
            text = "Time Blocked today",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(if (hasRecord) colors.primaryContainer else colors.innerCard)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text =
                    if (hasRecord) {
                        "Your daily record: ${formatHms(state.stats.bestDayMs / 1000L)}"
                    } else {
                        "No record set yet"
                    },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = if (hasRecord) colors.primary else colors.textSecondary,
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        FlipClock(
            totalSeconds = state.displayClockSeconds,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(20.dp))

        ModeAndDurationRow(
            state = state,
            onModeClick = onModeClick,
            onDurationClick = onDurationClick,
        )

        Spacer(modifier = Modifier.height(16.dp))
        PrimaryButton3D(
            text = "Block Now",
            leadingIcon = Icons.Rounded.PlayArrow,
            onClick = onBlockNowClick,
        )
    }
}

@Composable
private fun ModeAndDurationRow(
    state: HomeUiState,
    onModeClick: () -> Unit,
    onDurationClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val isAllApps = state.preferences.blockMode == BlockMode.ALL_APPS
    val iconPackages =
        if (isAllApps) {
            state.preferences.allowedPackages.toList().ifEmpty {
                state.installedApps.take(1).map { it.packageName }
            }
        } else {
            state.preferences.blockedPackages.toList()
        }
    val modeText =
        if (isAllApps) {
            "All apps"
        } else {
            val count = state.preferences.blockedPackages.size
            when {
                count > 3 -> "Specific apps +${count - 3}"
                else -> "Specific apps"
            }
        }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(colors.innerCard)
                    .clickable(onClick = onModeClick)
                    .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RealAppIconStack(packageNames = iconPackages)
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
                    .clickable(onClick = onDurationClick)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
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
    onReloadClick: () -> Unit,
    onAddClick: () -> Unit,
    onIntentionClick: (AppIntention) -> Unit,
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
                IconButton(onClick = onReloadClick) {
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
                        .size(40.dp)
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
                    IntentionTile(
                        intention = intention,
                        onClick = { onIntentionClick(intention) },
                    )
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
                    .padding(vertical = 15.dp),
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
private fun IntentionTile(
    intention: AppIntention,
    onClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val iconBitmap = rememberPackageIconBitmap(intention.packageName)

    Column(
        modifier =
            Modifier
                .width(106.dp)
                .clip(RoundedCornerShape(ScrollbaneRadii.Tile))
                .border(1.dp, colors.border, RoundedCornerShape(ScrollbaneRadii.Tile))
                .background(colors.card)
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp, horizontal = 12.dp),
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

private fun formatHms(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return "${h}h ${m}m ${s}s"
}
