package com.omarkarimli.calculator.presentation.calculator

import androidx.compose.runtime.Immutable
import com.omarkarimli.calculator.domain.editor.EditAction
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.CalculationError
import com.omarkarimli.calculator.domain.usecase.memory.MemoryOperation

/** Everything the calculator screen renders. Expression texts are canonical (not localized). */
@Immutable
data class CalculatorState(
    val atoms: List<String> = emptyList(),
    val previousExpression: String? = null,
    val preview: String? = null,
    val error: CalculationError? = null,
    val isResultShown: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val hasMemory: Boolean = false,
    val scientificExpanded: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
) {
    val expression: String get() = atoms.joinToString("")
}

/** User intents. */
sealed interface CalculatorIntent {
    data class Edit(val action: EditAction) : CalculatorIntent
    data object Evaluate : CalculatorIntent
    data object ToggleAngleMode : CalculatorIntent
    data object ToggleScientific : CalculatorIntent
    data class Memory(val operation: MemoryOperation) : CalculatorIntent
    data object MemoryRecall : CalculatorIntent
    data class LoadExpression(val expression: String) : CalculatorIntent
}

/** One-off events for the UI. */
sealed interface CalculatorEffect {
    /** A memory operation needed a value but the expression is not valid. */
    data object MemoryNeedsValue : CalculatorEffect
}
