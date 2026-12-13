package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrollbaneBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    showDragHandle: Boolean = true,
    containerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        shape =
            RoundedCornerShape(
                topStart = ScrollbaneRadii.BottomSheetTop,
                topEnd = ScrollbaneRadii.BottomSheetTop,
            ),
        containerColor = containerColor ?: colors.card,
        dragHandle =
            if (showDragHandle) {
                {
                    BottomSheetDefaults.DragHandle(
                        width = 42.dp,
                        height = 4.dp,
                        color = colors.textSecondary.copy(alpha = 0.45f),
                    )
                }
            } else {
                null
            },
        content = content,
    )
}
