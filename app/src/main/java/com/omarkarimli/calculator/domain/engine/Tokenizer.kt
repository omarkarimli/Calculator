package com.omarkarimli.calculator.domain.engine

/** Lexical tokens produced by [Tokenizer]. */
sealed interface Token {
    data class Number(val value: Double) : Token
    data class Constant(val value: Double) : Token
    data class Function(val function: MathFunction) : Token
    data class Operator(val symbol: String) : Token
    data class Postfix(val symbol: String) : Token
    data class Root(val symbol: String) : Token
    data object OpenParen : Token
    data object CloseParen : Token
}

class SyntaxException(message: String) : Exception(message)

/** Splits an expression string into [Token]s. Whitespace is ignored. */
object Tokenizer {

    fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> i = readNumber(input, i, tokens)
                input.startsWith(Symbols.RECIPROCAL, i) -> {
                    tokens += Token.Postfix(Symbols.RECIPROCAL); i += Symbols.RECIPROCAL.length
                }
                c == '+' -> { tokens += Token.Operator(Symbols.PLUS); i++ }
                c == '−' || c == '-' -> { tokens += Token.Operator(Symbols.MINUS); i++ }
                c == '×' || c == '*' -> { tokens += Token.Operator(Symbols.TIMES); i++ }
                c == '÷' || c == '/' -> { tokens += Token.Operator(Symbols.DIVIDE); i++ }
                c == '^' -> { tokens += Token.Operator(Symbols.POWER); i++ }
                c == '(' -> { tokens += Token.OpenParen; i++ }
                c == ')' -> { tokens += Token.CloseParen; i++ }
                c == '%' -> { tokens += Token.Postfix(Symbols.PERCENT); i++ }
                c == '!' -> { tokens += Token.Postfix(Symbols.FACTORIAL); i++ }
                c == '²' -> { tokens += Token.Postfix(Symbols.SQUARE); i++ }
                c == '³' -> { tokens += Token.Postfix(Symbols.CUBE); i++ }
                c == '√' -> { tokens += Token.Root(Symbols.SQRT); i++ }
                c == '∛' -> { tokens += Token.Root(Symbols.CBRT); i++ }
                c == 'π' -> { tokens += Token.Constant(Math.PI); i++ }
                else -> {
                    val function = MathFunction.byMatchOrder.firstOrNull { input.startsWith(it.token, i) }
                    when {
                        function != null -> {
                            tokens += Token.Function(function); i += function.token.length
                        }
                        c == 'e' -> { tokens += Token.Constant(Math.E); i++ }
                        else -> throw SyntaxException("Unexpected character '$c' at $i")
                    }
                }
            }
        }
        return tokens
    }

    private fun readNumber(input: String, start: Int, out: MutableList<Token>): Int {
        var i = start
        var seenDot = false
        var digits = 0
        val sb = StringBuilder()
        while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
            when (input[i]) {
                '.' -> {
                    if (seenDot) throw SyntaxException("Second decimal point at $i")
                    seenDot = true
                    sb.append('.')
                }
                else -> { digits++; sb.append(input[i]) }
            }
            i++
        }
        if (digits == 0) throw SyntaxException("Decimal point without digits at $start")
        if (i < input.length && input[i] == 'E') {
            sb.append('E')
            i++
            if (i < input.length && (input[i] == '−' || input[i] == '-' || input[i] == '+')) {
                if (input[i] != '+') sb.append('-')
                i++
            }
            var expDigits = 0
            while (i < input.length && input[i].isDigit()) {
                sb.append(input[i]); i++; expDigits++
            }
            if (expDigits == 0) throw SyntaxException("Exponent without digits at $i")
        }
        val value = sb.toString().toDoubleOrNull() ?: throw SyntaxException("Bad number '$sb'")
        out += Token.Number(value)
        return i
    }
}
