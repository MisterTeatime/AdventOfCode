package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*
import java.math.BigInteger

class Day05 {
    private val testInput = readInput("""2026\Day05_test""")
    private val input = readInput("""2026\Day05""")

    val name = "Day05"
    val expectedPart1 = 4268L
    val expectedPart2 = 35332647L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val buttons = input[0].trim().split(Regex("\\s+")).map { parseToken(it) }

        val reachableNumbers = mutableSetOf(BigInteger.ZERO)
        var frontier: Set<BigInteger> = setOf(BigInteger.ZERO)

        repeat(3) {
            val next = mutableSetOf<BigInteger>()

            for (number in frontier) {
                for (button in buttons) {
                    val result = button.apply(number)
                    if (reachableNumbers.add(result)) {
                        next.add(result)
                    }
                }
            }
            frontier = next
        }
        reachableNumbers.sumOf { it.toLong() }
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing {
        val buttons = input[0].trim().split(Regex("\\s+")).map { parseToken(it) }

        val reachableNumbers = mutableSetOf(BigInteger.ZERO)
        var frontier: Set<BigInteger> = setOf(BigInteger.ZERO)

        while (frontier.isNotEmpty()) {
            val next = mutableSetOf<BigInteger>()

            for (number in frontier) {
                for (button in buttons) {
                    val result = button.apply(number)
                    if (result.toString().length <= 4 && reachableNumbers.add(result)) {
                        next.add(result)
                    }
                }
            }
            frontier = next
        }
        reachableNumbers.sumOf { it.toLong() }
    }

    fun testPart2() = solvePart2(testInput)

    fun parseToken(token: String): Button {
        require(token.startsWith("[") && token.endsWith("]")) {
            "Ungültige Taste: $token"
        }

        val body = token.removeSurrounding("[", "]")

        return when {
            body == "oct" -> Octal
            body == "bksp" -> Backspace
            body.startsWith("*") -> Multiply(parseNumber(body.removePrefix("*"), token))
            body.startsWith("/") -> {
                val divisor = parseNumber(body.removePrefix("/"), token)
                require(divisor > BigInteger.ZERO) { "Ungültiger Teiler: $token" }
                Divide(divisor)
            }
            "->" in body -> {
                val (from, to) = body.split("->", limit = 2)
                Replace(parseNumber(from, token), parseNumber(to, token))
            }
            else -> Digit(parseNumber(body, token))
        }
    }
}

private fun parseNumber(text: String, token: String): BigInteger {
    require(text.isNotEmpty() && text.all { it in '0'..'9' }) {
        "Ungültige Taste: $token"
    }
    return text.toBigInteger()
}

sealed interface Button {
    fun apply(display: BigInteger): BigInteger
}

//[A]
data class Digit(val value: BigInteger) : Button {
    override fun apply(display: BigInteger): BigInteger {
        val digits = if (display == BigInteger.ZERO) {
            value.toString()
        } else {
            display.toString() + value.toString()
        }
        return digits.toBigInteger()
    }
}

//[*A]
data class Multiply(val factor: BigInteger) : Button {
    override fun apply(display: BigInteger): BigInteger = display * factor
}

//[/A]
data class Divide(val divisor: BigInteger) : Button {
    override fun apply(display: BigInteger): BigInteger = display / divisor
}

//[A->B]
data class Replace(val from: BigInteger, val to: BigInteger) : Button {
    override fun apply(display: BigInteger): BigInteger =
        BigInteger(display.toString().replace(from.toString(), to.toString()))
}

//[oct]
data object Octal : Button {
    override fun apply(display: BigInteger): BigInteger =
        BigInteger(display.toString(8))
}

//[bksp]
data object Backspace : Button {
    override fun apply(display: BigInteger): BigInteger {
        val digits = display.toString()
        return if (digits.length == 1) BigInteger.ZERO
        else digits.dropLast(1).toBigInteger()
    }
}