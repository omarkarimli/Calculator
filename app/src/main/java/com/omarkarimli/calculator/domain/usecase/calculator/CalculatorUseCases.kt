package com.omarkarimli.calculator.domain.usecase.calculator

import com.omarkarimli.calculator.domain.editor.EditAction
import com.omarkarimli.calculator.domain.editor.ExpressionEditor
import com.omarkarimli.calculator.domain.engine.ExpressionEngine
import com.omarkarimli.calculator.domain.engine.ResultFormatter
import com.omarkarimli.calculator.domain.engine.Symbols
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.CalculationError
import com.omarkarimli.calculator.domain.model.CalculationResult
import javax.inject.Inject

/** Outcome of evaluating an expression, with the result already formatted canonically. */
sealed interface Evaluation {
    data class Value(val number: Double, val text: String) : Evaluation
    data class Error(val error: CalculationError) : Evaluation
}

class EvaluateExpressionUseCase @Inject constructor(
    private val engine: ExpressionEngine,
    private val formatter: ResultFormatter,
) {
    operator fun invoke(expression: String, angleMode: AngleMode, precision: Int): Evaluation =
        when (val result = engine.evaluate(expression, angleMode)) {
            is CalculationResult.Success -> Evaluation.Value(result.value, formatter.format(result.value, precision))
            is CalculationResult.Failure -> Evaluation.Error(result.error)
        }
}

/**
 * Live preview shown under the expression while typing. Returns null when there is nothing
 * useful to show: an empty or incomplete expression, a plain number, or an invalid input.
 */
class PreviewResultUseCase @Inject constructor(
    private val evaluate: EvaluateExpressionUseCase,
) {
    operator fun invoke(atoms: List<String>, angleMode: AngleMode, precision: Int): String? {
        if (atoms.isEmpty() || isPlainNumber(atoms)) return null
        val result = evaluate(atoms.joinToString(""), angleMode, precision)
        return (result as? Evaluation.Value)?.text
    }

    private fun isPlainNumber(atoms: List<String>): Boolean {
        val body = if (atoms.first() == Symbols.MINUS) atoms.drop(1) else atoms
        return body.isNotEmpty() && body.all { it.length == 1 && (it[0].isDigit() || it == Symbols.DECIMAL) }
    }
}

class EditExpressionUseCase @Inject constructor(
    private val editor: ExpressionEditor,
) {
    operator fun invoke(atoms: List<String>, action: EditAction): List<String> = editor.apply(atoms, action)

    fun split(expression: String): List<String> = ExpressionEditor.split(expression)

    /** Atoms for a number so that it can be inserted into an expression (e.g. MR). */
    fun numberAtoms(canonical: String, existing: List<String>): List<String> {
        var atoms = existing
        val negative = canonical.startsWith(Symbols.MINUS)
        val digits = canonical.removePrefix(Symbols.MINUS)
        if (negative) {
            atoms = editor.apply(atoms, EditAction.OpenParenthesis)
            atoms = editor.apply(atoms, EditAction.Operator(Symbols.MINUS))
        } else if (atoms.isNotEmpty() && endsWithValue(atoms)) {
            atoms = atoms + Symbols.TIMES
        }
        return atoms + split(digits)
    }

    private fun endsWithValue(atoms: List<String>): Boolean {
        val last = atoms.last()
        return (last.length == 1 && last[0].isDigit()) || last == Symbols.DECIMAL || last == Symbols.CLOSE ||
            last in Symbols.CONSTANTS || last in Symbols.POSTFIX_OPERATORS
    }
}

/** Formats a number canonically (used for memory recall). */
class FormatNumberUseCase @Inject constructor(private val formatter: ResultFormatter) {
    operator fun invoke(value: Double, precision: Int): String = formatter.format(value, precision)
    operator fun invoke(value: java.math.BigDecimal, precision: Int): String = formatter.format(value, precision)
}
