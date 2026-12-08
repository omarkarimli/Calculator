package com.omarkarimli.calculator.presentation.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.omarkarimli.calculator.R
import com.omarkarimli.calculator.domain.editor.EditAction
import com.omarkarimli.calculator.domain.engine.MathFunction
import com.omarkarimli.calculator.domain.engine.Symbols
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.usecase.memory.MemoryOperation
import com.omarkarimli.calculator.presentation.components.AppIcons
import com.omarkarimli.calculator.presentation.components.KeyStyle
import com.omarkarimli.calculator.presentation.util.Strings

/** Everything needed to draw one key and react to it. */
@Immutable
data class KeySpec(
    val id: String,
    val label: String,
    val description: String,
    val style: KeyStyle,
    val intent: CalculatorIntent,
    val icon: ImageVector? = null,
    val longPressIntent: CalculatorIntent? = null,
    val enabled: Boolean = true,
    val selected: Boolean = false,
)

private fun edit(action: EditAction) = CalculatorIntent.Edit(action)

/** The main 4 × 5 keypad of the reference design. */
@Composable
fun mainKeys(decimalSeparator: Char, hasMemory: Boolean): List<List<KeySpec>> {
    @Composable
    fun digit(d: Char) = KeySpec("d$d", d.toString(), d.toString(), KeyStyle.NUMBER, edit(EditAction.Digit(d)))

    @Composable
    fun op(id: String, label: Int, cd: Int, symbol: String) =
        KeySpec(id, stringResource(label), stringResource(cd), KeyStyle.OPERATOR, edit(EditAction.Operator(symbol)))

    @Composable
    fun mem(id: String, label: Int, cd: Int, intent: CalculatorIntent, enabled: Boolean = true) =
        KeySpec(id, stringResource(label), stringResource(cd), KeyStyle.MEMORY, intent, enabled = enabled)

    return listOf(
        // Memory row, always visible above AC, ( ), %, ÷.
        listOf(
            mem("mc", R.string.key_mc, R.string.cd_mc, CalculatorIntent.Memory(MemoryOperation.CLEAR), hasMemory),
            mem("mr", R.string.key_mr, R.string.cd_mr, CalculatorIntent.MemoryRecall, hasMemory),
            mem("mplus", R.string.key_m_plus, R.string.cd_m_plus, CalculatorIntent.Memory(MemoryOperation.ADD)),
            mem("mminus", R.string.key_m_minus, R.string.cd_m_minus, CalculatorIntent.Memory(MemoryOperation.SUBTRACT)),
            mem("ms", R.string.key_ms, R.string.cd_ms, CalculatorIntent.Memory(MemoryOperation.STORE)),
        ),
        listOf(
            KeySpec(
                "ac", stringResource(R.string.key_ac), stringResource(R.string.cd_all_clear),
                KeyStyle.CLEAR, edit(EditAction.ClearAll),
            ),
            KeySpec(
                "paren", stringResource(R.string.label_parentheses), stringResource(R.string.cd_parentheses),
                KeyStyle.OPERATOR, edit(EditAction.SmartParenthesis),
            ),
            KeySpec(
                "percent", stringResource(R.string.label_percent), stringResource(R.string.cd_percent),
                KeyStyle.OPERATOR, edit(EditAction.Postfix(Symbols.PERCENT)),
            ),
            op("divide", R.string.label_divide, R.string.cd_divide, Symbols.DIVIDE),
        ),
        listOf(digit('7'), digit('8'), digit('9'), op("times", R.string.label_multiply, R.string.cd_multiply, Symbols.TIMES)),
        listOf(digit('4'), digit('5'), digit('6'), op("minus", R.string.label_minus, R.string.cd_minus, Symbols.MINUS)),
        listOf(digit('1'), digit('2'), digit('3'), op("plus", R.string.label_plus, R.string.cd_plus, Symbols.PLUS)),
        listOf(
            digit('0'),
            KeySpec(
                "decimal", decimalSeparator.toString(), stringResource(R.string.cd_decimal),
                KeyStyle.NUMBER, edit(EditAction.Decimal),
            ),
            KeySpec(
                "backspace", "", stringResource(R.string.cd_backspace), KeyStyle.NUMBER,
                edit(EditAction.Backspace), icon = AppIcons.Backspace, longPressIntent = edit(EditAction.ClearAll),
            ),
            KeySpec(
                "equals", stringResource(R.string.label_equals), stringResource(R.string.cd_equals),
                KeyStyle.EQUALS, CalculatorIntent.Evaluate,
            ),
        ),
    )
}

/** Scientific keys: 5 rows of 6 functions. */
@Composable
fun scientificKeys(angleMode: AngleMode): List<List<KeySpec>> {
    @Composable
    fun fn(function: MathFunction) = KeySpec(
        function.name, stringResource(Strings.functionLabel(function)),
        stringResource(Strings.functionDescription(function)), KeyStyle.FUNCTION, edit(EditAction.Function(function)),
    )

    @Composable
    fun sci(id: String, label: Int, cd: Int, action: EditAction) =
        KeySpec(id, stringResource(label), stringResource(cd), KeyStyle.FUNCTION, edit(action))

    val angleLabel = if (angleMode == AngleMode.DEG) R.string.key_deg else R.string.key_rad
    val angleCd = if (angleMode == AngleMode.DEG) R.string.cd_angle_mode_deg else R.string.cd_angle_mode_rad
    return listOf(
        listOf(
            KeySpec(
                "angle", stringResource(angleLabel), stringResource(angleCd), KeyStyle.FUNCTION,
                CalculatorIntent.ToggleAngleMode, selected = true,
            ),
            fn(MathFunction.SIN), fn(MathFunction.COS), fn(MathFunction.TAN),
            KeySpec("pi", stringResource(R.string.label_pi), stringResource(R.string.cd_pi), KeyStyle.FUNCTION, edit(EditAction.Constant(Symbols.PI))),
            KeySpec("e", stringResource(R.string.label_e), stringResource(R.string.cd_euler), KeyStyle.FUNCTION, edit(EditAction.Constant(Symbols.EULER))),
        ),
        listOf(
            fn(MathFunction.ASIN), fn(MathFunction.ACOS), fn(MathFunction.ATAN),
            fn(MathFunction.SINH), fn(MathFunction.COSH), fn(MathFunction.TANH),
        ),
        listOf(
            fn(MathFunction.LOG), fn(MathFunction.LN), fn(MathFunction.LOG2),
            sci("epow", R.string.label_e_power, R.string.cd_e_power, EditAction.EulerPower),
            sci("tenpow", R.string.label_ten_power, R.string.cd_ten_power, EditAction.TenPower),
            sci("exp", R.string.key_exp, R.string.cd_exp, EditAction.Exponent),
        ),
        listOf(
            sci("sqrt", R.string.label_sqrt, R.string.cd_sqrt, EditAction.Root(Symbols.SQRT)),
            sci("cbrt", R.string.label_cbrt, R.string.cd_cbrt, EditAction.Root(Symbols.CBRT)),
            sci("square", R.string.label_square, R.string.cd_square, EditAction.Postfix(Symbols.SQUARE)),
            sci("cube", R.string.label_cube, R.string.cd_cube, EditAction.Postfix(Symbols.CUBE)),
            sci("power", R.string.label_power, R.string.cd_power, EditAction.Operator(Symbols.POWER)),
            sci("reciprocal", R.string.label_reciprocal, R.string.cd_reciprocal, EditAction.Postfix(Symbols.RECIPROCAL)),
        ),
        listOf(
            sci("open", R.string.label_open, R.string.cd_open_paren, EditAction.OpenParenthesis),
            sci("close", R.string.label_close, R.string.cd_close_paren, EditAction.CloseParenthesis),
            sci("factorial", R.string.label_factorial, R.string.cd_factorial, EditAction.Postfix(Symbols.FACTORIAL)),
            fn(MathFunction.ABS).copy(label = stringResource(R.string.label_abs)),
            sci("sign", R.string.label_plus_minus, R.string.cd_plus_minus, EditAction.ToggleSign),
            sci("ce", R.string.key_c, R.string.cd_clear_entry, EditAction.ClearEntry),
        ),
    )
}
