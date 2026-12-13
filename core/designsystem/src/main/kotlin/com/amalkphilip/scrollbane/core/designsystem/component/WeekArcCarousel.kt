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
        val centerPillWidth = 76.dp
        val spacing = 10.dp
        val horizontalPadding = ((maxWidth - centerPillWidth) / 2f).coerceAtLeast(16.dp)

        LazyRow(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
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
                            ((itemCenter - viewportCenter) / (itemInfo.size.toFloat() * 1.12f)).coerceIn(-2.5f, 2.5f)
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
    val rotationDeg = arcOffset * 9.5f
    val arcDropDp = (abs(arcOffset) * abs(arcOffset)) * 10.5f

    val pillWidth = if (day.isToday) 76.dp else 66.dp
    val pillHeight = if (day.isToday) 132.dp else 116.dp
    val bgColor = if (day.isToday) Color.White else Color.White.copy(alpha = 0.14f)
    val borderColor = if (day.isToday) Color.White else Color.White.copy(alpha = 0.28f)
    val dayNameColor = if (day.isToday) colors.primary else Color.White.copy(alpha = 0.88f)
    val dayNumColor = if (day.isToday) colors.primary else Color.White
    val statusDesc = weekDayStatusDescription(day)

    Column(
        modifier =
            Modifier
                .width(pillWidth)
                .height(pillHeight)
                .graphicsLayer {
                    rotationZ = rotationDeg
                    translationY = arcDropDp * density
                }
                .clip(RoundedCornerShape(ScrollbaneRadii.Pill))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(ScrollbaneRadii.Pill))
                .clickable(onClick = onClick)
                .padding(top = if (day.isToday) 14.dp else 12.dp, bottom = 10.dp)
                .semantics {
                    contentDescription = "${day.dayOfWeek} ${day.dayOfMonth}, $statusDesc"
                },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.dayOfWeek,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = dayNameColor,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = day.dayOfMonth,
                fontSize = if (day.isToday) 16.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                color = dayNumColor,
            )
        }

        WeekDayStatusBadge(day = day)
    }
}

private fun weekDayStatusDescription(day: WeekDayItem): String =
    when {
        day.goalMet -> "goal completed"
        day.isToday -> "today"
        day.isFuture -> "upcoming"
        else -> "past day"
    }

@Composable
private fun WeekDayStatusBadge(day: WeekDayItem) {
    val colors = ScrollbaneTheme.colors
    val badgeSize = if (day.isToday) 46.dp else 38.dp
    val checkSize = if (day.isToday) 22.dp else 18.dp

    when {
        day.goalMet -> {
            Box(
                modifier =
                    Modifier
                        .size(badgeSize)
                        .clip(CircleShape)
                        .background(colors.success),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(checkSize),
                )
            }
        }

        day.isFuture -> {
            Box(
                modifier =
                    Modifier
                        .size(badgeSize)
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape),
            )
        }

        else -> {
            Box(
                modifier =
                    Modifier
                        .size(badgeSize)
                        .clip(CircleShape)
                        .background(Color(0xFFDCDFE6)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color(0xFF8A8F9E),
                    modifier = Modifier.size(checkSize),
                )
            }
        }
    }
}
