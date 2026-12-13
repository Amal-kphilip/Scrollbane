package com.amalkphilip.scrollbane.feature.schedules

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import kotlin.math.abs

private val presetEmojis = listOf("🧘", "🧑‍💻", "🌙", "🌞", "🍴", "⛳", "💪", "📚", "🎯", "📵")

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EmojiPickerDialog(
    currentEmoji: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var draft by remember(currentEmoji) { mutableStateOf(currentEmoji) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.card,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Select an Emoji",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                )

                OutlinedTextField(
                    value = draft,
                    onValueChange = { value ->
                        if (value.length <= 6) draft = value
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    presetEmojis.forEach { item ->
                        val selected = draft == item
                        Box(
                            modifier =
                                Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) colors.primaryContainer else colors.innerCard)
                                    .clickable { draft = item },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = item, fontSize = 20.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = colors.primary)
                    }
                    TextButton(
                        onClick = {
                            onSelect(draft.trim().ifEmpty { currentEmoji })
                            onDismiss()
                        },
                    ) {
                        Text("Done", color = colors.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun WheelTimePickerDialog(
    initialMinuteOfDay: Int,
    onSelectMinuteOfDay: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val initialIsPm = initialMinuteOfDay >= 720
    val rawHour24 = (initialMinuteOfDay / 60) % 24
    val initialHour12 =
        when {
            rawHour24 == 0 -> 12
            rawHour24 > 12 -> rawHour24 - 12
            else -> rawHour24
        }
    val initialMinStep = ((initialMinuteOfDay % 60) / 5) * 5

    val hours = remember { (1..12).map { it.toString().padStart(2, '0') } }
    val minutes = remember { (0..55 step 5).map { it.toString().padStart(2, '0') } }
    val periods = remember { listOf("AM", "PM") }

    var selectedHourIdx by remember { mutableIntStateOf((initialHour12 - 1).coerceIn(0, 11)) }
    var selectedMinIdx by remember { mutableIntStateOf((initialMinStep / 5).coerceIn(0, 11)) }
    var selectedPeriodIdx by remember { mutableIntStateOf(if (initialIsPm) 1 else 0) }

    fun emitSelection(
        hIdx: Int,
        mIdx: Int,
        pIdx: Int,
    ) {
        val h12 = hIdx + 1
        val minutePart = mIdx * 5
        val isPm = pIdx == 1
        val h24 =
            when {
                isPm && h12 < 12 -> h12 + 12
                !isPm && h12 == 12 -> 0
                else -> h12
            }
        onSelectMinuteOfDay(h24 * 60 + minutePart)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.card,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Center highlight pill bar across the 3 wheel columns
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.innerCard),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WheelColumn(
                        items = hours,
                        initialIndex = selectedHourIdx,
                        onSelectedIndexChange = { idx ->
                            selectedHourIdx = idx
                            emitSelection(idx, selectedMinIdx, selectedPeriodIdx)
                        },
                    )
                    WheelColumn(
                        items = minutes,
                        initialIndex = selectedMinIdx,
                        onSelectedIndexChange = { idx ->
                            selectedMinIdx = idx
                            emitSelection(selectedHourIdx, idx, selectedPeriodIdx)
                        },
                    )
                    WheelColumn(
                        items = periods,
                        initialIndex = selectedPeriodIdx,
                        onSelectedIndexChange = { idx ->
                            selectedPeriodIdx = idx
                            emitSelection(selectedHourIdx, selectedMinIdx, idx)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    initialIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val rowHeight = 46.dp
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centeredIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo
                .minByOrNull { abs((it.offset + it.size / 2) - viewportCenter) }
                ?.index ?: initialIndex
        }
    }

    LaunchedEffect(centeredIndex) {
        onSelectedIndexChange(centeredIndex.coerceIn(0, items.lastIndex))
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(vertical = rowHeight * 2),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.height(rowHeight * 5),
    ) {
        itemsIndexed(items) { index, text ->
            val distance = abs(index - centeredIndex)
            val textColor =
                when (distance) {
                    0 -> colors.textPrimary
                    1 -> colors.textSecondary
                    else -> colors.textSecondary.copy(alpha = 0.35f)
                }
            Box(
                modifier =
                    Modifier
                        .height(rowHeight)
                        .clickable { onSelectedIndexChange(index) }
                        .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = text,
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (distance == 0) 22.sp else 19.sp,
                            fontWeight = if (distance == 0) FontWeight.Bold else FontWeight.Normal,
                        ),
                    color = textColor,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
