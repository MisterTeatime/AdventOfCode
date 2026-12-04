package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day04 {
    private val testInput = readInput("""2026\Day04_test""")
    private val input = readInput("""2026\Day04""")

    val name = "Day04"
    val expectedPart1 = 16L
    val expectedPart2 = 16L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        input.sumOf { minimumInstructionLength(it).toLong() }
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing {
        minimumInstructionLength(input.joinToString("")).toLong()
    }

    fun testPart2() = solvePart2(testInput)

    fun minimumInstructionLength(code: String): Int {
        require(code.isNotEmpty()) { "Barcode must not be empty" }

        for (length in 1..code.length) {
            val instruction = CharArray(length)
            var matches = true

            for (index in code.indices) {
                val color = code[index]
                if (color == '?') continue

                val instructionIndex = index % length
                val existingColor = instruction[instructionIndex]
                if (existingColor != '\u0000' && existingColor != color) {
                    matches = false
                    break
                }
                instruction[instructionIndex] = color
            }

            if (matches) return length
        }

        error("No valid instruction found for barcode: $code")
    }
}