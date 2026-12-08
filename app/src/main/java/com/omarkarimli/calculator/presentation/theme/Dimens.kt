package com.omarkarimli.calculator.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Spacing, sizing and elevation tokens shared by all screens. */
object Dimens {
    val spaceXs = 4.dp
    val spaceS = 8.dp
    val spaceM = 12.dp
    val spaceL = 16.dp
    val spaceXl = 24.dp

    val keyGapMin = 6.dp
    val keyGapMax = 14.dp

    /** Keypad buttons never grow beyond this, so tablets don't get huge buttons. */
    val keyMaxSize = 112.dp
    val keyMinTouchTarget = 48.dp
    val scientificKeyMaxHeight = 52.dp
    val scientificKeyMinHeight = 32.dp

    val topBarHeight = 56.dp
    val controlRowHeight = 40.dp
    val displayMinHeight = 112.dp

    /** Max content width of form-like screens (history, converter, settings) on large displays. */
    val contentMaxWidth = 640.dp
    val keypadMaxWidthPortrait = 520.dp
}