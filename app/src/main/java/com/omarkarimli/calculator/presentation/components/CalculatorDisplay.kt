package com.omarkarimli.calculator.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omarkarimli.calculator.presentation.theme.CalculatorTextStyles
import com.omarkarimli.calculator.presentation.theme.CalculatorThemeExt

/**
 * One line of text that uses the largest font size between [minSize] and [maxSize] that fits the
 * width. If the text does not fit even at [minSize], it scrolls horizontally and stays scrolled to
 * the end, where the user is typing.
 */
@Composable
fun AutoSizeText(
    text: String,
    maxSize: TextUnit,
    minSize: TextUnit,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    showCursor: Boolean = false,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.CenterEnd) {
        val available = with(density) { maxWidth.toPx() } - with(density) { CURSOR_SPACE.toPx() }
        val fontSize = remember(text, available, maxSize, minSize) {
            var size = maxSize.value
            while (size > minSize.value) {
                val width = measurer.measure(text, style.copy(fontSize = size.sp), maxLines = 1, softWrap = false).size.width
                if (width <= available) break
                size -= 2f
            }
            size.coerceAtLeast(minSize.value).sp
        }
        val scroll = rememberScrollState()
        LaunchedEffect(text, scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
        Row(
            modifier = Modifier.horizontalScroll(scroll),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = style,
                fontSize = fontSize,
                color = color,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.End,
            )
            if (showCursor) BlinkingCursor(color = color, height = with(density) { (fontSize * 1.05f).toDp() })
        }
    }
}

@Composable
private fun BlinkingCursor(color: Color, height: androidx.compose.ui.unit.Dp) {
    val transition = rememberInfiniteTransition(label = "cursor")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(530), RepeatMode.Reverse),
        label = "cursorAlpha",
    )
    Spacer(Modifier.width(2.dp))
    Spacer(
        Modifier
            .width(2.dp)
            .height(height)
            .alpha(if (alpha > 0.5f) 1f else 0f)
            .background(color),
    )
}

@Composable
fun ExpressionDisplay(
    text: String,
    maxSize: TextUnit,
    minSize: TextUnit,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    showCursor: Boolean = true,
    color: Color = CalculatorThemeExt.colors.expressionText,
) {
    AutoSizeText(
        text = text,
        maxSize = maxSize,
        minSize = minSize,
        color = color,
        style = CalculatorTextStyles.expression,
        showCursor = showCursor,
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "$accessibilityLabel: $text" },
    )
}

@Composable
fun ResultDisplay(
    text: String?,
    isError: Boolean,
    maxSize: TextUnit,
    minSize: TextUnit,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
) {
    val colors = CalculatorThemeExt.colors
    AnimatedContent(
        targetState = text.orEmpty() to isError,
        transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(90)) },
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
        label = "result",
    ) { (value, error) ->
        AutoSizeText(
            text = value,
            maxSize = maxSize,
            minSize = minSize,
            color = if (error) colors.errorText else colors.resultText,
            style = CalculatorTextStyles.result,
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    if (value.isNotEmpty()) contentDescription = "$accessibilityLabel: $value"
                    liveRegion = LiveRegionMode.Polite
                },
        )
    }
}

/**
 * The calculator display: the previous expression (after "="), the current expression and the
 * live result or error. Math is always laid out left-to-right, also in RTL locales.
 */
@Composable
fun CalculatorDisplay(
    previousExpression: String?,
    expression: String,
    result: String?,
    isError: Boolean,
    expressionLabel: String,
    resultLabel: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.BottomEnd) {
            // Scale the type with the room the display has.
            val heightFactor = (maxHeight.value / 260f).coerceIn(0.55f, 1f)
            val expressionMax = (72f * heightFactor).coerceAtLeast(34f).sp
            val resultMax = (34f * heightFactor).coerceAtLeast(20f).sp
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 6.dp, Alignment.Bottom),
            ) {
                if (!previousExpression.isNullOrEmpty()) {
                    AutoSizeText(
                        text = previousExpression,
                        maxSize = resultMax,
                        minSize = 16.sp,
                        color = CalculatorThemeExt.colors.secondaryText,
                        style = CalculatorTextStyles.result,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                ExpressionDisplay(
                    text = expression,
                    maxSize = expressionMax,
                    minSize = 28.sp,
                    accessibilityLabel = expressionLabel,
                )
                ResultDisplay(
                    text = result,
                    isError = isError,
                    maxSize = resultMax,
                    minSize = 16.sp,
                    accessibilityLabel = resultLabel,
                )
            }
        }
    }
}

private val CURSOR_SPACE = 6.dp
