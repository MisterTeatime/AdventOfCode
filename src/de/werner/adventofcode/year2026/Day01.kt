package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day01 {
    private val testInput = readInput("""2026\Day01_test""")
    private val input = readInput("""2026\Day01""")

    val expectedPart1: Long = 186276L
    val expectedPart2: Long = 193050L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        input
            .map { it.toLong() }
            .groupingBy {it}
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map {it.key}
            .reduce { product, entry -> product * entry }
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing {
        input
            .map { it.toLong() }
            .groupingBy {it}
            .eachCount()
            .entries
            .sortedBy { it.value }
            .take(3)
            .map {it.key}
            .reduce { product, entry -> product * entry }
    }

    fun testPart2() = solvePart2(testInput)

}

