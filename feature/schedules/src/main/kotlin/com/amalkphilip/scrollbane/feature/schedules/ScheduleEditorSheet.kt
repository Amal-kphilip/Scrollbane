package com.amalkphilip.scrollbane.feature.schedules

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneBottomSheet
import com.amalkphilip.scrollbane.core.designsystem.component.SelectAppsBottomSheet
import com.amalkphilip.scrollbane.core.designsystem.component.SelectableAppOption
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.gamification.XpCalculator
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import java.time.DayOfWeek

private class ScheduleEditorFormState(
    editing: BlockSchedule?,
    defaultBlockedPackages: Set<String>,
) {
    var name by mutableStateOf(editing?.name ?: "Scrollbane")
    var emoji by mutableStateOf(editing?.emoji ?: "🧘")
    var startMin by mutableIntStateOf(editing?.startMin ?: (12 * 60))
    var endMin by mutableIntStateOf(editing?.endMin ?: (13 * 60))
    var daysMask by mutableIntStateOf(editing?.daysMask ?: ScheduleCalculator.WEEKDAYS_MASK)
    var strict by mutableStateOf(editing?.strict ?: false)
    var blockMode by mutableStateOf(BlockMode.SPECIFIC_APPS)
    var selectedPackages by mutableStateOf(
        editing?.blockedPackages?.ifEmpty { defaultBlockedPackages } ?: defaultBlockedPackages,
    )
    var showEmojiDialog by mutableStateOf(false)
    var editingTimeForStart by mutableStateOf<Boolean?>(null)
    var showAppPicker by mutableStateOf(false)

    val durationMin: Int
        get() = if (endMin > startMin) endMin - startMin else (1440 - startMin) + endMin

    fun togglePackage(pkg: String) {
        selectedPackages = if (pkg in selectedPackages) selectedPackages - pkg else selectedPackages + pkg
    }
}

@Suppress("LongParameterList")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleEditorSheet(
    editing: BlockSchedule?,
    installedApps: List<InstalledApp>,
    defaultBlockedPackages: Set<String>,
    onSave: (String, String, Int, Int, Int, Boolean, Set<String>) -> Unit,
    onDelete: ((BlockSchedule) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val form =
        remember(editing, defaultBlockedPackages) {
            ScheduleEditorFormState(editing, defaultBlockedPackages)
        }
    val xpPreview = XpCalculator.calculateScheduleXp(form.durationMin)
    val sheetBg = if (colors.isDark) colors.surface else Color(0xFFF3F4F7)

    ScrollbaneBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = sheetBg,
    ) {
        ScheduleEditorSheetBody(
            name = form.name,
            emoji = form.emoji,
            startMin = form.startMin,
            endMin = form.endMin,
            daysMask = form.daysMask,
            strict = form.strict,
            blockMode = form.blockMode,
            selectedCount = form.selectedPackages.size,
            xpPreview = xpPreview,
            showRemove = editing != null && onDelete != null,
            onNameChange = { form.name = it },
            onEmojiClick = { form.showEmojiDialog = true },
            onClickStart = { form.editingTimeForStart = true },
            onClickEnd = { form.editingTimeForStart = false },
            onSelectMode = { form.blockMode = it },
            onOpenAppList = { form.showAppPicker = true },
            onToggleStrict = { form.strict = it },
            onToggleDay = { form.daysMask = ScheduleCalculator.toggleDay(form.daysMask, it) },
            onSave = {
                val pkgs = if (form.blockMode == BlockMode.ALL_APPS) emptySet() else form.selectedPackages
                onSave(form.name, form.emoji, form.startMin, form.endMin, form.daysMask, form.strict, pkgs)
            },
            onRemove = { editing?.let { onDelete?.invoke(it) } },
        )
    }

    ScheduleEditorDialogs(
        showEmojiDialog = form.showEmojiDialog,
        emoji = form.emoji,
        editingTimeForStart = form.editingTimeForStart,
        startMin = form.startMin,
        endMin = form.endMin,
        showAppPicker = form.showAppPicker,
        installedApps = installedApps,
        selectedPackages = form.selectedPackages,
        onSelectEmoji = { form.emoji = it },
        onDismissEmoji = { form.showEmojiDialog = false },
        onSelectMinuteOfDay = { isStart, updated ->
            if (isStart) form.startMin = updated else form.endMin = updated
        },
        onDismissTime = { form.editingTimeForStart = null },
        onTogglePackage = form::togglePackage,
        onDismissAppPicker = { form.showAppPicker = false },
    )
}

@Suppress("LongParameterList")
@Composable
private fun ScheduleEditorDialogs(
    showEmojiDialog: Boolean,
    emoji: String,
    editingTimeForStart: Boolean?,
    startMin: Int,
    endMin: Int,
    showAppPicker: Boolean,
    installedApps: List<InstalledApp>,
    selectedPackages: Set<String>,
    onSelectEmoji: (String) -> Unit,
    onDismissEmoji: () -> Unit,
    onSelectMinuteOfDay: (Boolean, Int) -> Unit,
    onDismissTime: () -> Unit,
    onTogglePackage: (String) -> Unit,
    onDismissAppPicker: () -> Unit,
) {
    if (showEmojiDialog) {
        EmojiPickerDialog(
            currentEmoji = emoji,
            onSelect = onSelectEmoji,
            onDismiss = onDismissEmoji,
        )
    }
    if (editingTimeForStart != null) {
        WheelTimePickerDialog(
            initialMinuteOfDay = if (editingTimeForStart) startMin else endMin,
            onSelectMinuteOfDay = { updated -> onSelectMinuteOfDay(editingTimeForStart, updated) },
            onDismiss = onDismissTime,
        )
    }
    if (showAppPicker) {
        SelectAppsBottomSheet(
            apps = installedApps.map { SelectableAppOption(it.packageName, it.label) },
            selectedPackages = selectedPackages,
            singleSelection = false,
            onTogglePackage = onTogglePackage,
            onDone = onDismissAppPicker,
            onDismiss = onDismissAppPicker,
        )
    }
}

@Composable
private fun ScheduleNameAndEmojiCard(
    emoji: String,
    name: String,
    onEmojiClick: () -> Unit,
    onNameChange: (String) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card)
                .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onEmojiClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = emoji, fontSize = 30.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = name,
                onValueChange = onNameChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Edit session name",
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ScheduleStartEndCard(
    startMin: Int,
    endMin: Int,
    onClickStart: () -> Unit,
    onClickEnd: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card)
                .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClickStart)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Starts", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Text(
                text = ScheduleCalculator.formatMinute(startMin),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 18.dp),
            color = colors.border.copy(alpha = 0.7f),
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClickEnd)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Ends", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Text(
                text = ScheduleCalculator.formatMinute(endMin),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun ScheduleEditorSheetBody(
    name: String,
    emoji: String,
    startMin: Int,
    endMin: Int,
    daysMask: Int,
    strict: Boolean,
    blockMode: BlockMode,
    selectedCount: Int,
    xpPreview: Int,
    showRemove: Boolean,
    onNameChange: (String) -> Unit,
    onEmojiClick: () -> Unit,
    onClickStart: () -> Unit,
    onClickEnd: () -> Unit,
    onSelectMode: (BlockMode) -> Unit,
    onOpenAppList: () -> Unit,
    onToggleStrict: (Boolean) -> Unit,
    onToggleDay: (DayOfWeek) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Scheduled Session",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        ScheduleNameAndEmojiCard(
            emoji = emoji,
            name = name,
            onEmojiClick = onEmojiClick,
            onNameChange = onNameChange,
        )
        ScheduleStartEndCard(
            startMin = startMin,
            endMin = endMin,
            onClickStart = onClickStart,
            onClickEnd = onClickEnd,
        )
        ScheduleBlockingConfigCards(
            blockMode = blockMode,
            selectedCount = selectedCount,
            strict = strict,
            onSelectMode = onSelectMode,
            onOpenAppList = onOpenAppList,
            onToggleStrict = onToggleStrict,
        )
        ScheduleDaysCard(daysMask = daysMask, onToggleDay = onToggleDay)
        Text(
            text =
                buildAnnotatedString {
                    append("You'll earn ⚡ ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.textPrimary)) {
                        append("$xpPreview XP")
                    }
                    append(" for each session")
                },
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        )
        PrimaryButton3D(text = "Save", onClick = onSave)
        if (showRemove) {
            PrimaryButton3D(
                text = "Remove",
                containerColor = Color(0xFFEB4D3D),
                edgeColor = Color(0xFFF6C2BD),
                onClick = onRemove,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun ScheduleBlockingConfigCards(
    blockMode: BlockMode,
    selectedCount: Int,
    strict: Boolean,
    onSelectMode: (BlockMode) -> Unit,
    onOpenAppList: () -> Unit,
    onToggleStrict: (Boolean) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card)
                .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
    ) {
        ScheduleBlockingTypeRow(blockMode = blockMode, onSelectMode = onSelectMode)
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 18.dp),
            color = colors.border.copy(alpha = 0.7f),
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Beast Mode (Strict)", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            Switch(
                checked = strict,
                onCheckedChange = onToggleStrict,
                colors =
                    SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.primary,
                    ),
            )
        }
    }

    if (blockMode == BlockMode.SPECIFIC_APPS) {
        ScheduleBlockListCard(selectedCount = selectedCount, onClick = onOpenAppList)
    }
}

@Composable
private fun ScheduleBlockingTypeRow(
    blockMode: BlockMode,
    onSelectMode: (BlockMode) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var modeMenuOpen by remember { mutableStateOf(false) }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { modeMenuOpen = true }
                .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Blocking Type", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Box {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (blockMode == BlockMode.ALL_APPS) "All Apps" else "Specific Apps",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.primary,
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            DropdownMenu(expanded = modeMenuOpen, onDismissRequest = { modeMenuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("All Apps") },
                    onClick = {
                        onSelectMode(BlockMode.ALL_APPS)
                        modeMenuOpen = false
                    },
                )
                DropdownMenuItem(
                    text = { Text("Specific Apps") },
                    onClick = {
                        onSelectMode(BlockMode.SPECIFIC_APPS)
                        modeMenuOpen = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ScheduleBlockListCard(
    selectedCount: Int,
    onClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card)
                .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Block List", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$selectedCount apps", style = MaterialTheme.typography.bodyLarge, color = colors.primary)
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Only these apps will be blocked",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun ScheduleDaysCard(
    daysMask: Int,
    onToggleDay: (DayOfWeek) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val summaryLabel =
        when (daysMask) {
            ScheduleCalculator.EVERY_DAY_MASK -> "Every day"
            ScheduleCalculator.WEEKDAYS_MASK -> "Weekdays"
            ScheduleCalculator.WEEKENDS_MASK -> "Weekends"
            else -> "Custom"
        }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card)
                .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("On these days:", style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
            Text(summaryLabel, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DayOfWeek.entries.forEach { day ->
                val active = ScheduleCalculator.isDayIncluded(daysMask, day)
                DayCircleChip(
                    letter = day.name.take(1),
                    active = active,
                    onClick = { onToggleDay(day) },
                )
            }
        }
    }
}

@Composable
private fun DayCircleChip(
    letter: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val activeFill = if (colors.isDark) colors.primary else Color(0xFF8EA1F8)
    val inactiveStroke = colors.border

    Box(
        modifier =
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(
                    if (active) {
                        Modifier.background(activeFill)
                    } else {
                        Modifier
                    },
                )
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (!active) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = inactiveStroke,
                    style =
                        Stroke(
                            width = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                        ),
                )
            }
        }
        Text(
            text = letter,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (active) Color.White else colors.primary.copy(alpha = 0.7f),
        )
    }
}
