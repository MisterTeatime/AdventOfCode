package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*
import java.math.BigInteger

class Day11 {
    private val testInput = readInput("""2026\Day11_test""")
    private val input = readInput("""2026\Day11""")

    val name = "Day11"
    val expectedPart1 = 3545L
    val expectedPart2 = 40L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val instructions = getInstructions(input)
        processInstructions(instructions, 2026L)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing {
        val instructions = getInstructions(input)
        processInstructionsReversed(instructions, 2026L)
    }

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

    fun processInstructionsReversed(instructions: List<Instruction>, target: Long): Long {
        val targetValue = BigInteger.valueOf(target)
        var candidates = listOf(Interval(targetValue, targetValue))

        for ((operation, value, condition) in instructions.reversed()) {
            val previousCandidates = mutableListOf<Interval>()
            val operand = BigInteger.valueOf(value)

            for (candidate in candidates) {
                val prevAcc = when (operation) {
                    Operation.ADD_TO_ACC -> Interval(candidate.start - operand, candidate.end - operand)
                    Operation.SUBTRACT_ACC_FROM_VALUE -> Interval(operand - candidate.end, operand - candidate.start)
                }

                if (condition == null) {
                    previousCandidates.add(prevAcc)
                } else {
                    val threshold = BigInteger.valueOf(condition.value)
                    when (condition.comparison) {
                        Comparison.LESS_THAN -> {
                            previousCandidates.addIfValid(prevAcc.start, minOf(prevAcc.end, threshold - BigInteger.ONE))
                            previousCandidates.addIfValid(maxOf(candidate.start, threshold), candidate.end)
                        }
                        Comparison.GREATER_THAN -> {
                            previousCandidates.addIfValid(maxOf(prevAcc.start, threshold + BigInteger.ONE), prevAcc.end)
                            previousCandidates.addIfValid(candidate.start, minOf(candidate.end, threshold))
                        }
                    }
                }
            }
            candidates = mergeIntervals(previousCandidates)
        }
        return candidates.fold(BigInteger.ZERO) { count, interval ->
            count + interval.end - interval.start + BigInteger.ONE
        }.longValueExact()
    }

    private data class Interval(val start: BigInteger, val end: BigInteger)

    private fun MutableList<Interval>.addIfValid(start: BigInteger, end: BigInteger) {
        if (start <= end) add(Interval(start, end))
    }

    private fun mergeIntervals(intervals: List<Interval>): List<Interval> {
        val merged = mutableListOf<Interval>()
        for (interval in intervals.sortedBy { it.start }) {
            val last = merged.lastOrNull()
            if (last != null && interval.start <= last.end + BigInteger.ONE) {
                merged[merged.lastIndex] = Interval(last.start, maxOf(last.end, interval.end))
            } else {
                merged.add(interval)
            }
        }
        return merged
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