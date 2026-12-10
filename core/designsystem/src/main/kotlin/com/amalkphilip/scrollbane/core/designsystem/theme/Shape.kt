package com.amalkphilip.scrollbane.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object ScrollbaneRadii {
    val Card = 28.dp
    val InnerCard = 18.dp
    val Pill = 999.dp
    val BottomSheetTop = 32.dp
    val FlipDigit = 16.dp
    val Tile = 20.dp
}

val ScrollbaneShapes =
    Shapes(
        extraSmall = RoundedCornerShape(12.dp),
        small = RoundedCornerShape(16.dp),
        medium = RoundedCornerShape(ScrollbaneRadii.InnerCard),
        large = RoundedCornerShape(ScrollbaneRadii.Card),
        extraLarge = RoundedCornerShape(ScrollbaneRadii.BottomSheetTop),
    )
