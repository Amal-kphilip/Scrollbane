package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import kotlin.math.abs

@Immutable
data class WeekDayItem(
    val dayOfWeek: String,
    val dayOfMonth: String,
    val isToday: Boolean,
    val isFuture: Boolean,
    val goalMet: Boolean,
)

@Composable
fun WeekArcCarousel(
    days: List<WeekDayItem>,
    onDayClick: (WeekDayItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val todayIndex =
        remember(days) {
            days.indexOfFirst { it.isToday }.coerceAtLeast(0)
        }
    val listState = rememberLazyListState()
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    LaunchedEffect(todayIndex, days.size) {
        if (days.isNotEmpty()) {
            listState.scrollToItem(todayIndex)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val pillWidth = 68.dp
        val spacing = 10.dp
        val horizontalPadding = ((maxWidth - pillWidth) / 2f).coerceAtLeast(16.dp)

        LazyRow(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(days, key = { idx, item -> "${item.dayOfWeek}_${item.dayOfMonth}_$idx" }) { index, day ->
                val layoutInfo by remember { derivedStateOf { listState.layoutInfo } }
                val centerOffset =
                    remember(layoutInfo, index) {
                        val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == index }
                        if (itemInfo != null && layoutInfo.viewportSize.width > 0) {
                            val viewportCenter = layoutInfo.viewportSize.width / 2f
                            val itemCenter = itemInfo.offset + itemInfo.size / 2f
                            ((itemCenter - viewportCenter) / (itemInfo.size.toFloat() * 1.15f)).coerceIn(-2.5f, 2.5f)
                        } else {
                            (index - todayIndex).toFloat().coerceIn(-2.5f, 2.5f)
                        }
                    }

                WeekDayPill(
                    day = day,
                    arcOffset = centerOffset,
                    onClick = { onDayClick(day) },
                )
            }
        }
    }
}

@Composable
private fun WeekDayPill(
    day: WeekDayItem,
    arcOffset: Float,
    onClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val rotationDeg = arcOffset * 6.5f
    val arcDropDp = (abs(arcOffset) * abs(arcOffset)) * 5.5f

    val bgColor =
        when {
            day.isToday -> Color.White
            else -> Color.White.copy(alpha = 0.14f)
        }
    val borderColor =
        when {
            day.isToday -> Color.White
            else -> Color.White.copy(alpha = 0.28f)
        }
    val dayNameColor =
        when {
            day.isToday -> colors.primary
            else -> Color.White.copy(alpha = 0.85f)
        }
    val dayNumColor =
        when {
            day.isToday -> colors.primary
            else -> Color.White
        }

    Column(
        modifier =
            Modifier
                .width(68.dp)
                .height(106.dp)
                .graphicsLayer {
                    rotationZ = rotationDeg
                    translationY = arcDropDp * density
                }
                .clip(RoundedCornerShape(ScrollbaneRadii.Pill))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(ScrollbaneRadii.Pill))
                .clickable(onClick = onClick)
                .padding(vertical = 10.dp)
                .semantics {
                    contentDescription = "${day.dayOfWeek} ${day.dayOfMonth}, " +
                        if (day.goalMet) {
                            "goal completed"
                        } else if (day.isToday) {
                            "today"
                        } else {
                            "upcoming"
                        }
                },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.dayOfWeek,
                style = MaterialTheme.typography.labelSmall,
                color = dayNameColor,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = day.dayOfMonth,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = dayNumColor,
            )
        }

        WeekDayStatusBadge(day = day)
    }
}

@Composable
private fun WeekDayStatusBadge(day: WeekDayItem) {
    val colors = ScrollbaneTheme.colors
    when {
        day.goalMet && !day.isToday -> {
            Box(
                modifier =
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.success),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        day.isToday -> {
            Box(
                modifier =
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (day.goalMet) colors.success else Color(0xFFD9DCE3),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = if (day.goalMet) Color.White else Color(0xFF7B808E),
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        else -> {
            Box(
                modifier =
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            )
        }
    }
}
