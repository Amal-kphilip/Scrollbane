package com.amalkphilip.scrollbane.feature.schedules

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneBottomSheet
import com.amalkphilip.scrollbane.core.designsystem.component.Stepper
import com.amalkphilip.scrollbane.core.designsystem.component.XpPill
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.gamification.XpCalculator
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import java.time.DayOfWeek

private val emojiChoices = listOf("🌙", "☀️", "🧑‍💻", "🍴", "⛳", "💪", "🧘", "📚")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScheduleEditorSheet(
    editing: BlockSchedule?,
    onSave: (String, String, Int, Int, Int, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var emoji by remember(editing) { mutableStateOf(editing?.emoji ?: "🌙") }
    var startMin by remember(editing) { mutableIntStateOf(editing?.startMin ?: (22 * 60)) }
    var endMin by remember(editing) { mutableIntStateOf(editing?.endMin ?: (5 * 60)) }
    var daysMask by remember(editing) {
        mutableIntStateOf(editing?.daysMask ?: ScheduleCalculator.EVERY_DAY_MASK)
    }
    var strict by remember(editing) { mutableStateOf(editing?.strict ?: false) }

    val durationMin = if (endMin > startMin) endMin - startMin else (1440 - startMin) + endMin
    val xpPreview = XpCalculator.calculateScheduleXp(durationMin)

    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (editing == null) "New Scheduled Session" else "Edit Schedule",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                )
                XpPill(xp = xpPreview, prefix = "+")
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Session name") },
                placeholder = { Text("e.g. Deep Work") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                emojiChoices.forEach { item ->
                    val selected = item == emoji
                    Box(
                        modifier =
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (selected) colors.primaryContainer else colors.innerCard)
                                .clickable { emoji = item },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = item, fontSize = 20.sp)
                    }
                }
            }

            ScheduleTimeAndDaysSection(
                startMin = startMin,
                endMin = endMin,
                daysMask = daysMask,
                onStartChange = { startMin = it },
                onEndChange = { endMin = it },
                onToggleDay = { daysMask = ScheduleCalculator.toggleDay(daysMask, it) },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Strict (Beast Mode)", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                Switch(checked = strict, onCheckedChange = { strict = it })
            }

            PrimaryButton3D(
                text = "Save Schedule",
                onClick = { onSave(name, emoji, startMin, endMin, daysMask, strict) },
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ScheduleTimeAndDaysSection(
    startMin: Int,
    endMin: Int,
    daysMask: Int,
    onStartChange: (Int) -> Unit,
    onEndChange: (Int) -> Unit,
    onToggleDay: (DayOfWeek) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Start", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Stepper(
            valueText = ScheduleCalculator.formatMinute(startMin),
            compact = true,
            onDecrement = { onStartChange((startMin - 30 + 1440) % 1440) },
            onIncrement = { onStartChange((startMin + 30) % 1440) },
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("End", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Stepper(
            valueText = ScheduleCalculator.formatMinute(endMin),
            compact = true,
            onDecrement = { onEndChange((endMin - 30 + 1440) % 1440) },
            onIncrement = { onEndChange((endMin + 30) % 1440) },
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DayOfWeek.entries.forEach { day ->
            val active = ScheduleCalculator.isDayIncluded(daysMask, day)
            Box(
                modifier =
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (active) colors.primary else colors.innerCard)
                        .clickable { onToggleDay(day) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = day.name.take(1),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (active) Color.White else colors.textSecondary,
                )
            }
        }
    }
}
