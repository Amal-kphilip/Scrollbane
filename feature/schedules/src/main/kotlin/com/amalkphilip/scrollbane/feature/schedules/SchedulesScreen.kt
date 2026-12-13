package com.amalkphilip.scrollbane.feature.schedules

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.CurvedSkyBackdrop
import com.amalkphilip.scrollbane.core.designsystem.component.IdeaCard
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.component.SelectAppsBottomSheet
import com.amalkphilip.scrollbane.core.designsystem.component.SelectableAppOption
import com.amalkphilip.scrollbane.core.designsystem.component.SessionCard
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.model.ScheduleTemplate
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import kotlinx.coroutines.launch

@Suppress("UnusedParameter")
@Composable
fun SchedulesRoute(
    onOpenBlockedApps: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SchedulesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showEditor by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<BlockSchedule?>(null) }
    var showBlockedAppsSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = ScrollbaneTheme.colors.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        SchedulesScreen(
            state = state,
            onOpenBlockedApps = { showBlockedAppsSheet = true },
            onNewSchedule = {
                editingSchedule = null
                showEditor = true
            },
            onOpenScheduleEditor = {
                editingSchedule = it
                showEditor = true
            },
            onAddTemplate = viewModel::addFromTemplate,
            modifier = Modifier.padding(innerPadding),
        )
    }

    if (showBlockedAppsSheet) {
        SelectAppsBottomSheet(
            apps = state.installedApps.map { SelectableAppOption(it.packageName, it.label) },
            selectedPackages = state.globalBlockedPackages,
            singleSelection = false,
            onTogglePackage = { pkg ->
                val next =
                    if (pkg in state.globalBlockedPackages) {
                        state.globalBlockedPackages - pkg
                    } else {
                        state.globalBlockedPackages + pkg
                    }
                viewModel.setGlobalBlockedPackages(next)
            },
            onDone = { showBlockedAppsSheet = false },
            onDismiss = { showBlockedAppsSheet = false },
        )
    }

    if (showEditor) {
        ScheduleEditorSheet(
            editing = editingSchedule,
            installedApps = state.installedApps,
            defaultBlockedPackages = state.globalBlockedPackages,
            onSave = { name, emoji, startMin, endMin, daysMask, strict, pkgs ->
                viewModel.saveSchedule(
                    existingId = editingSchedule?.id,
                    name = name,
                    emoji = emoji,
                    startMin = startMin,
                    endMin = endMin,
                    daysMask = daysMask,
                    strict = strict,
                    blockedPackages = pkgs,
                )
                showEditor = false
            },
            onDelete = { schedule ->
                showEditor = false
                viewModel.deleteSchedule(schedule)
                scope.launch {
                    val result =
                        snackbarHostState.showSnackbar(
                            message = "${schedule.name} removed",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short,
                        )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDelete()
                    }
                }
            },
            onDismiss = { showEditor = false },
        )
    }
}

@Composable
private fun SchedulesScreen(
    state: SchedulesUiState,
    onOpenBlockedApps: () -> Unit,
    onNewSchedule: () -> Unit,
    onOpenScheduleEditor: (BlockSchedule) -> Unit,
    onAddTemplate: (ScheduleTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(colors.headerGradientStart, colors.headerGradientMid),
                        ),
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Text(
                text = "Scheduled Sessions",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
        ) {
            CurvedSkyBackdrop(height = 210.dp, curveDepth = 38.dp)

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ActiveSchedulesCard(
                    schedules = state.activeSchedules,
                    onOpenBlockedApps = onOpenBlockedApps,
                    onNewSchedule = onNewSchedule,
                    onOpenScheduleEditor = onOpenScheduleEditor,
                )

                IdeasCard(
                    ideas = state.ideas,
                    onAddTemplate = onAddTemplate,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ActiveSchedulesCard(
    schedules: List<BlockSchedule>,
    onOpenBlockedApps: () -> Unit,
    onNewSchedule: () -> Unit,
    onOpenScheduleEditor: (BlockSchedule) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Active",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Manage your scheduled blocking sessions",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
        )

        if (schedules.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                schedules.forEach { schedule ->
                    SessionCard(
                        emoji = schedule.emoji,
                        title = schedule.name,
                        timeRange = ScheduleCalculator.formatTimeRange(schedule.startMin, schedule.endMin),
                        xpReward = schedule.xpReward,
                        onMoreClick = { onOpenScheduleEditor(schedule) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                    .border(1.dp, colors.border, RoundedCornerShape(ScrollbaneRadii.InnerCard))
                    .background(colors.card)
                    .clickable(onClick = onOpenBlockedApps)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.textPrimary)
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Blocked Apps",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))
        PrimaryButton3D(
            text = "New Scheduled Session",
            leadingIcon = Icons.Rounded.AddCircle,
            onClick = onNewSchedule,
        )
    }
}

@Composable
private fun IdeasCard(
    ideas: List<ScheduleTemplate>,
    onAddTemplate: (ScheduleTemplate) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Ideas",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ideas.forEach { idea ->
                IdeaCard(
                    emoji = idea.emoji,
                    title = idea.name,
                    timeRange = ScheduleCalculator.formatTimeRange(idea.startMin, idea.endMin),
                    xpReward = idea.xpReward,
                    onAddClick = { onAddTemplate(idea) },
                )
            }
        }
    }
}
