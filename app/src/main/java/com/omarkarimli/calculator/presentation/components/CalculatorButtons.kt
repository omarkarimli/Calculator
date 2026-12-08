package com.omarkarimli.calculator.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.omarkarimli.calculator.presentation.theme.CalculatorTextStyles
import com.omarkarimli.calculator.presentation.theme.CalculatorThemeExt

/** Visual role of a key, which decides its colours (see the reference design). */
enum class KeyStyle { NUMBER, OPERATOR, CLEAR, EQUALS, FUNCTION, MEMORY }

@Immutable
data class KeyColors(val container: Color, val content: Color)

@Composable
fun keyColors(style: KeyStyle, selected: Boolean = false): KeyColors {
    val c = CalculatorThemeExt.colors
    return when {
        selected -> KeyColors(c.clearKey, c.onClearKey)
        style == KeyStyle.NUMBER -> KeyColors(c.numberKey, c.onNumberKey)
        style == KeyStyle.OPERATOR -> KeyColors(c.operatorKey, c.onOperatorKey)
        style == KeyStyle.CLEAR -> KeyColors(c.clearKey, c.onClearKey)
        style == KeyStyle.EQUALS -> KeyColors(c.equalsKey, c.onEqualsKey)
        style == KeyStyle.FUNCTION -> KeyColors(c.functionKey, c.onFunctionKey)
        else -> KeyColors(c.functionKey, c.onFunctionKey)
    }
}

/**
 * Base keypad button. It fills the size its parent gives it: a square cell gives a circle and a
 * wide cell gives a pill, so the keypad can resize freely. When pressed, the shape morphs to a
 * rounded square, as tactile feedback.
 *
 * @param labelScale label size as a fraction of the button's shorter side.
 */
@Composable
fun CalculatorButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.NUMBER,
    enabled: Boolean = true,
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    content: @Composable (side: Dp, color: Color) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val corner by animateFloatAsState(
        targetValue = if (pressed) 28f else 50f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "keyCorner",
    )
    val colors = keyColors(style, selected)
    val container by animateColorAsState(colors.container, label = "keyContainer")
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(percent = corner.toInt()))
            .background(container)
            .combinedClickable(
                interactionSource = interaction,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = contentDescription
                if (selected) this.selected = true
            }
            .alpha(if (enabled) 1f else 0.38f),
        contentAlignment = Alignment.Center,
    ) {
        content(min(maxWidth, maxHeight), colors.content)
    }
}

/** Single-line key label sized from the button size and shrunk further for long labels. */
@Composable
fun KeyLabel(text: String, side: Dp, color: Color, scale: Float, maxWidth: Dp? = null) {
    val byHeight = side.value * scale
    val byWidth = maxWidth?.let { it.value * 0.8f / (text.length.coerceAtLeast(1) * 0.58f) } ?: Float.MAX_VALUE
    val size = minOf(byHeight, byWidth).coerceIn(11f, 40f)
    Text(
        text = text,
        color = color,
        style = CalculatorTextStyles.key,
        fontSize = size.sp,
        maxLines = 1,
        softWrap = false,
        textAlign = TextAlign.Center,
    )
}

@Composable
fun NumberButton(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = TextKey(label, contentDescription, onClick, modifier, KeyStyle.NUMBER, MAIN_LABEL_SCALE)

@Composable
fun OperatorButton(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.OPERATOR,
    onLongClick: (() -> Unit)? = null,
) = TextKey(label, contentDescription, onClick, modifier, style, MAIN_LABEL_SCALE, onLongClick = onLongClick)

@Composable
fun IconKey(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.NUMBER,
    onLongClick: (() -> Unit)? = null,
) {
    CalculatorButton(onClick, contentDescription, modifier, style, onLongClick = onLongClick) { side, color ->
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size((side.value * 0.34f).coerceIn(18f, 40f).dp))
    }
}

@Composable
fun ScientificFunctionButton(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    CalculatorButton(onClick, contentDescription, modifier, KeyStyle.FUNCTION, selected = selected) { side, color ->
        BoxWithConstraints(contentAlignment = Alignment.Center) {
            KeyLabel(label, side, color, SCIENTIFIC_LABEL_SCALE, maxWidth)
        }
    }
}

@Composable
fun MemoryButton(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    CalculatorButton(onClick, contentDescription, modifier, KeyStyle.MEMORY, enabled = enabled) { side, color ->
        BoxWithConstraints(contentAlignment = Alignment.Center) {
            KeyLabel(label, side, color, SCIENTIFIC_LABEL_SCALE, maxWidth)
        }
    }
}

@Composable
private fun TextKey(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier,
    style: KeyStyle,
    scale: Float,
    onLongClick: (() -> Unit)? = null,
) {
    CalculatorButton(onClick, contentDescription, modifier, style, onLongClick = onLongClick) { side, color ->
        Box(contentAlignment = Alignment.Center) { KeyLabel(label, side, color, scale) }
    }
}

private const val MAIN_LABEL_SCALE = 0.40f
private const val SCIENTIFIC_LABEL_SCALE = 0.44f
