package com.amalkphilip.scrollbane.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Immutable
data class SelectableAppOption(
    val packageName: String,
    val label: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectAppsBottomSheet(
    apps: List<SelectableAppOption>,
    selectedPackages: Set<String>,
    singleSelection: Boolean,
    onTogglePackage: (String) -> Unit,
    onDone: () -> Unit,
    onDismiss: () -> Unit,
    title: String = "Select Apps",
) {
    val colors = ScrollbaneTheme.colors
    var searchQuery by remember { mutableStateOf("") }

    val filtered =
        remember(apps, searchQuery) {
            if (searchQuery.isBlank()) {
                apps
            } else {
                val q = searchQuery.trim().lowercase()
                apps.filter { it.label.lowercase().contains(q) }
            }
        }

    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.84f)
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                )
                TextButton(onClick = onDone) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (colors.isDark) colors.innerCard else Color(0xFFF6F7F9))
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search apps...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    val isSelected = app.packageName in selectedPackages
                    SelectAppRow(
                        app = app,
                        isSelected = isSelected,
                        singleSelection = singleSelection,
                        onClick = { onTogglePackage(app.packageName) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectAppRow(
    app: SelectableAppOption,
    isSelected: Boolean,
    singleSelection: Boolean,
    onClick: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val bitmap = rememberPackageIconBitmap(app.packageName)

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier =
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primary,
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )

        if (singleSelection) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors =
                    RadioButtonDefaults.colors(
                        selectedColor = colors.primary,
                        unselectedColor = colors.textSecondary,
                    ),
            )
        } else {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onClick() },
                colors =
                    CheckboxDefaults.colors(
                        checkedColor = colors.primary,
                        uncheckedColor = colors.textSecondary,
                    ),
            )
        }
    }
}
