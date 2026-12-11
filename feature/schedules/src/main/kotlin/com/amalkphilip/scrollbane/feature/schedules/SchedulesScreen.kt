package com.amalkphilip.scrollbane.feature.schedules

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.EmptyState
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.IdeaCard
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.component.SessionCard
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.model.ScheduleTemplate
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import kotlinx.coroutines.launch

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

    Scaffold(
        modifier = modifier,
        containerColor = ScrollbaneTheme.colors.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        SchedulesScreen(
            state = state,
            onOpenBlockedApps = onOpenBlockedApps,
            onNewSchedule = {
                editingSchedule = null
                showEditor = true
            },
            onEditSchedule = {
                editingSchedule = it
                showEditor = true
            },
            onPauseToday = viewModel::pauseToday,
            onDeleteSchedule = { schedule ->
                viewModel.deleteSchedule(schedule)
                scope.launch {
                    val result =
                        snackbarHostState.showSnackbar(
                            message = "${schedule.name} deleted",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short,
                        )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDelete()
                    }
                }
            },
            onAddTemplate = viewModel::addFromTemplate,
            modifier = Modifier.padding(innerPadding),
        )
    }

    if (showEditor) {
        ScheduleEditorSheet(
            editing = editingSchedule,
            onSave = { name, emoji, startMin, endMin, daysMask, strict ->
                viewModel.saveSchedule(
                    existingId = editingSchedule?.id,
                    name = name,
                    emoji = emoji,
                    startMin = startMin,
                    endMin = endMin,
                    daysMask = daysMask,
                    strict = strict,
                )
                showEditor = false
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
    onEditSchedule: (BlockSchedule) -> Unit,
    onPauseToday: (String) -> Unit,
    onDeleteSchedule: (BlockSchedule) -> Unit,
    onAddTemplate: (ScheduleTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface)
                .verticalScroll(rememberScrollState()),
    ) {
        GradientHeader {
            Text(
                text = "Scheduled Sessions",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ActiveSchedulesCard(
                schedules = state.activeSchedules,
                onOpenBlockedApps = onOpenBlockedApps,
                onNewSchedule = onNewSchedule,
                onEditSchedule = onEditSchedule,
                onPauseToday = onPauseToday,
                onDeleteSchedule = onDeleteSchedule,
            )

            IdeasCard(
                ideas = state.ideas,
                onAddTemplate = onAddTemplate,
            )
        }
    }
}

@Composable
private fun ActiveSchedulesCard(
    schedules: List<BlockSchedule>,
    onOpenBlockedApps: () -> Unit,
    onNewSchedule: () -> Unit,
    onEditSchedule: (BlockSchedule) -> Unit,
    onPauseToday: (String) -> Unit,
    onDeleteSchedule: (BlockSchedule) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneCard {
        Text(
            text = "Active",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Manage your scheduled blocking sessions",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (schedules.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.CalendarMonth,
                title = "No active schedules",
                subtitle = "Add a template below or create a custom schedule.",
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                schedules.forEach { schedule ->
                    var menuExpanded by remember { mutableStateOf(false) }
                    Box {
                        SessionCard(
                            emoji = schedule.emoji,
                            title = schedule.name,
                            timeRange = ScheduleCalculator.formatTimeRange(schedule.startMin, schedule.endMin),
                            xpReward = schedule.xpReward,
                            onMoreClick = { menuExpanded = true },
                        )
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    menuExpanded = false
                                    onEditSchedule(schedule)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Pause today") },
                                onClick = {
                                    menuExpanded = false
                                    onPauseToday(schedule.id)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteSchedule(schedule)
                                },
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                    .background(colors.innerCard)
                    .clickable(onClick = onOpenBlockedApps)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.textPrimary)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Blocked Apps",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textSecondary)
        }

        Spacer(modifier = Modifier.height(14.dp))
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
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
