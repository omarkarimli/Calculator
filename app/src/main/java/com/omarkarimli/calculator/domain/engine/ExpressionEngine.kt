package com.omarkarimli.calculator.domain.engine

import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.CalculationError
import com.omarkarimli.calculator.domain.model.CalculationResult
import javax.inject.Inject
import javax.inject.Singleton

/** Tokenizes, parses and evaluates calculator expressions. Never throws. */
@Singleton
class ExpressionEngine @Inject constructor() {

    /**
     * @param autoCloseParentheses appends missing `)` at the end, so that `√(144` evaluates as
     * `√(144)`, which is what users expect when they press `=`.
     */
    fun evaluate(
        expression: String,
        angleMode: AngleMode,
        autoCloseParentheses: Boolean = true,
    ): CalculationResult {
        val source = if (autoCloseParentheses) closeParentheses(expression) else expression
        return try {
            val tokens = Tokenizer.tokenize(source)
            val ast = Parser.parse(tokens)
            CalculationResult.Success(Evaluator(angleMode).evaluate(ast))
        } catch (e: SyntaxException) {
            CalculationResult.Failure(CalculationError.SYNTAX)
        } catch (e: EvaluationException) {
            CalculationResult.Failure(e.error)
        } catch (e: ArithmeticException) {
            CalculationResult.Failure(CalculationError.DOMAIN)
        } catch (e: StackOverflowError) {
            CalculationResult.Failure(CalculationError.OVERFLOW)
        }
    }

    private fun closeParentheses(expression: String): String {
        var open = 0
        for (c in expression) {
            if (c == '(') open++ else if (c == ')') open--
            if (open < 0) return expression // more ')' than '(' is a syntax error; leave it
        }
        return if (open > 0) expression + ")".repeat(open) else expression
    }
}
