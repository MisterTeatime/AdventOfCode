package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day11 {
    private val testInput = readInput("""2026\Day11_test""")
    private val input = readInput("""2026\Day11""")

    val name = "Day11"
    val expectedPart1 = 3545L
    val expectedPart2 = 1L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val instructions = getInstructions(input)
        processInstructions(instructions, 2026L)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing { input.size.toLong() }

    fun testPart2() = solvePart2(testInput)

    fun getInstructions(input: List<String>): List<Instruction> = buildList {
        for (line in input) {
            val parts = line.split(" if ", limit = 2)
            val operationPart = parts[0].split(" ")
            val conditionText = parts.getOrNull(1)

            val (operation, value) = if (operationPart[2] == "acc") {
                Operation.ADD_TO_ACC to operationPart[4].toLong()
            } else {
                Operation.SUBTRACT_ACC_FROM_VALUE to operationPart[2].toLong()
            }

            add(Instruction(
                operation = operation,
                value = value,
                condition = conditionText?.let { text ->
                    val parts = text.split(" ")
                    val comparison = when (parts[1]) {
                        ">" -> Comparison.GREATER_THAN
                        "<" -> Comparison.LESS_THAN
                        else -> error("unbekannter Vergleichsoperator: ${parts[1]}")
                    }
                    Condition(
                        comparison = comparison,
                        value = parts[2].toLong()
                    )
                }
            ))
        }
    }

    fun processInstructions(instructions: List<Instruction>, initialAcc: Long = 0): Long {
        var acc = initialAcc
        for ((operation, value, condition) in instructions) {
            val conditionMet = condition?.let { cond ->
                when (cond.comparison) {
                    Comparison.LESS_THAN -> acc < cond.value
                    Comparison.GREATER_THAN -> acc > cond.value
                }
            } ?: true

            if (conditionMet) {
                when (operation) {
                    Operation.ADD_TO_ACC -> acc += value
                    Operation.SUBTRACT_ACC_FROM_VALUE -> acc = value - acc
                }
            }
        }
        return acc
    }

    enum class Operation {
        ADD_TO_ACC,
        SUBTRACT_ACC_FROM_VALUE
    }

    enum class Comparison {
        LESS_THAN,
        GREATER_THAN
    }

    data class Condition(
        val comparison: Comparison,
        val value: Long
    )

    data class Instruction(
        val operation: Operation,
        val value: Long,
        val condition: Condition? = null
    )
}