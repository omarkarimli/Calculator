package com.omarkarimli.calculator.domain.engine

/** Abstract syntax tree produced by [Parser]. */
sealed interface Node {
    data class Num(val value: Double) : Node
    data class Negate(val operand: Node) : Node
    data class Binary(val operator: String, val left: Node, val right: Node) : Node
    data class Postfix(val operator: String, val operand: Node) : Node
    data class Func(val function: MathFunction, val argument: Node) : Node
    data class Root(val symbol: String, val operand: Node) : Node
}

/**
 * Recursive-descent parser with the usual precedence, from lowest to highest:
 *
 * ```
 * additive       := multiplicative (("+" | "−") multiplicative)*
 * multiplicative := unary (("×" | "÷") unary | <implicit ×> power)*
 * unary          := ("−" | "+") unary | power
 * power          := postfix ("^" unary)?            // right-associative, −2^2 = −(2^2)
 * postfix        := primary ("!" | "%" | "²" | "³" | "⁻¹")*
 * primary        := number | constant | function group | root operand | "(" additive ")"
 * ```
 *
 * Implicit multiplication covers inputs such as `2π`, `3(4+1)` and `2sin(30)`.
 */
class Parser private constructor(private val tokens: List<Token>) {
    private var pos = 0

    companion object {
        fun parse(tokens: List<Token>): Node {
            if (tokens.isEmpty()) throw SyntaxException("Empty expression")
            val parser = Parser(tokens)
            val node = parser.parseAdditive()
            if (parser.pos != tokens.size) throw SyntaxException("Unexpected token ${tokens[parser.pos]}")
            return node
        }
    }

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun next(): Token = tokens.getOrNull(pos++) ?: throw SyntaxException("Unexpected end")

    private fun isOperator(token: Token?, vararg symbols: String) =
        token is Token.Operator && token.symbol in symbols

    private fun parseAdditive(): Node {
        var left = parseMultiplicative()
        while (isOperator(peek(), Symbols.PLUS, Symbols.MINUS)) {
            val op = (next() as Token.Operator).symbol
            left = Node.Binary(op, left, parseMultiplicative())
        }
        return left
    }

    private fun parseMultiplicative(): Node {
        var left = parseUnary()
        while (true) {
            val token = peek()
            left = when {
                isOperator(token, Symbols.TIMES, Symbols.DIVIDE) -> {
                    val op = (next() as Token.Operator).symbol
                    Node.Binary(op, left, parseUnary())
                }
                startsOperand(token) -> Node.Binary(Symbols.TIMES, left, parsePower())
                else -> return left
            }
        }
    }

    private fun startsOperand(token: Token?) = when (token) {
        is Token.Number, is Token.Constant, is Token.Function, is Token.Root, Token.OpenParen -> true
        else -> false
    }

    private fun parseUnary(): Node = when {
        isOperator(peek(), Symbols.MINUS) -> { next(); Node.Negate(parseUnary()) }
        isOperator(peek(), Symbols.PLUS) -> { next(); parseUnary() }
        else -> parsePower()
    }

    private fun parsePower(): Node {
        val base = parsePostfix()
        if (isOperator(peek(), Symbols.POWER)) {
            next()
            return Node.Binary(Symbols.POWER, base, parseUnary())
        }
        return base
    }

    private fun parsePostfix(): Node {
        var node = parsePrimary()
        while (true) {
            val token = peek()
            if (token is Token.Postfix) {
                next()
                node = Node.Postfix(token.symbol, node)
            } else {
                return node
            }
        }
    }

    private fun parsePrimary(): Node = when (val token = next()) {
        is Token.Number -> Node.Num(token.value)
        is Token.Constant -> Node.Num(token.value)
        is Token.Function -> Node.Func(token.function, parseOperand())
        is Token.Root -> Node.Root(token.symbol, parseOperand())
        Token.OpenParen -> parseGroupBody()
        else -> throw SyntaxException("Unexpected token $token")
    }

    /** Operand of a function or root: a parenthesised group, or a (possibly negated) postfix term. */
    private fun parseOperand(): Node = when {
        peek() == Token.OpenParen -> { next(); parseGroupBody() }
        isOperator(peek(), Symbols.MINUS) -> { next(); Node.Negate(parseOperand()) }
        else -> parsePostfix()
    }

    private fun parseGroupBody(): Node {
        if (peek() == Token.CloseParen) throw SyntaxException("Empty parentheses")
        val inner = parseAdditive()
        if (next() != Token.CloseParen) throw SyntaxException("Missing ')'")
        return inner
    }
}
