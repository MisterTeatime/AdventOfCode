package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day12 {
    private val testInput = readInput("""2026\Day12_test""")
    private val input = readInput("""2026\Day12""")

    val name = "Day12"
    val expectedPart1 = 19472200L
    val expectedPart2 = 1L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val rooms = parseInput(input)
        0L
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing { input.size.toLong() }

    fun testPart2() = solvePart2(testInput)

    fun parseInput(input: List<String>): Map<Char, Room> = buildMap {
        var index = 0

        fun skipEmptyLines() {
            while (index < input.size && input[index].isBlank()) {
                index++
            }
        }

        skipEmptyLines()

        while (index < input.size) {
            val label = input[index].substringAfter('"').substringBefore('"').single()
            val recursive = mutableListOf<String>()
            val mundane = mutableListOf<String>()

            index++

            skipEmptyLines()

            while (index < input.size && input[index].isNotBlank()) {
                recursive.add(input[index])
                index++
            }

            skipEmptyLines()

            while (index < input.size && input[index].isNotBlank()) {
                mundane.add(input[index])
                index++
            }

            put(label, Room(label, recursive, mundane))
            skipEmptyLines()
        }
    }

    data class Room(
        val label: Char,
        val recursive: List<String>,
        val mundane: List<String>
    )
}