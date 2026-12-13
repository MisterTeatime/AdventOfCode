package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day08 {
    private val testInput = readInput("""2026\Day08_test""")
    private val input = readInput("""2026\Day08""")

    val name = "Day{DayNumber}"
    val expectedPart1 = "dceacbed"
    val expectedPart2 = ""

    fun solvePart1(input: List<String> = this.input): String = timing {
        val seed = StringBuilder(input[0].substringAfter(':').trim())
        val passwordStart = input[1].substringAfter(':').trim().toInt() - 1
        val length = input[2].substringAfter(':').trim().toInt()
        var run = 1

        do {
            seed.extend(run++)
        } while (seed.length < passwordStart + length)

        seed.substring(passwordStart, passwordStart + length)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): String = timing { "${input.size.toLong()}" }

    fun testPart2() = solvePart2(testInput)

    fun StringBuilder.extend(n: Int): StringBuilder {
        val startIndex = n - 1

        val segment = substring(startIndex, startIndex + n).reversed()
        append(segment)
        return this
    }
}

