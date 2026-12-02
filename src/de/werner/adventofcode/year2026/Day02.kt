package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day02 {
    private val testInput = readInput("""2026\Day02_test""")
    private val input = readInput("""2026\Day02""")

    val expectedPart1: Int = 35
    val expectedPart2: Int = 32

    val RING = "roygbv"

    fun solvePart1(input: List<String> = this.input): Int = timing {
        val program = input[0]
        ("r$program").zipWithNext(::distance).sum()
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Int = timing {
        val program = maximizeProgram(input[0])
        ("r$program").zipWithNext(::distance).sum()
    }

    fun testPart2() = solvePart2(testInput)

    fun distance(from: Char, to: Char): Int {
        val f = RING.indexOf(from)
        val t = RING.indexOf(to)
        require(f >= 0 && t >= 0) { "Unbekannter Wegpunkt: $from / $to" }
        return (t-f-1).mod(RING.length) + 1
    }

    fun maximizeProgram(program: String, start: Char = 'r'): String =
        program.toList()
            .sortedWith(
                compareBy<Char> { it != start }
                    .thenByDescending { RING.indexOf(it) }
            )
            .joinToString("")
}