package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day09 {
    private val testInput = readInput("""2026\Day09_test""")
    private val input = readInput("""2026\Day09""")

    val name = "Day09"
    val expectedPart1 = 1853455L
    val expectedPart2 = 662985L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val fixedGrid = fixGrid(input)
        calculateCosts(fixedGrid)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing { input.size.toLong() }

    fun testPart2() = solvePart2(testInput)

    fun fixGrid(input: List<String>): List<String> {

        val grid = input.map { it.toCharArray() }

        var changed = false

        do {
            changed = false
            for (y in grid.indices) {
                for (x in grid[y].indices) {

                    if (grid[y][x] != '.') continue

                    val point = Point2D(x, y)
                    val connections = Direction.entries.associateWith { hasConnection(grid, point, it) }

                    val yesDirections = connections.filterValues { it == Connection.YES }.keys
                    val possibleDirections = connections.filterValues { it != Connection.NO }.keys

                    val pipeDirections = when {
                        yesDirections.size == 2 -> yesDirections
                        possibleDirections.size == 2 -> possibleDirections
                        else -> null
                    }

                    if (pipeDirections != null) {
                        val pipeChar = when (pipeDirections) {
                            setOf(Direction.UP, Direction.DOWN) -> '|'
                            setOf(Direction.LEFT, Direction.RIGHT) -> '-'
                            setOf(Direction.UP, Direction.RIGHT) -> 'L'
                            setOf(Direction.RIGHT, Direction.DOWN) -> 'F'
                            setOf(Direction.DOWN, Direction.LEFT) -> '7'
                            setOf(Direction.LEFT, Direction.UP) -> 'J'
                            else -> error("Unerwartete Richtungskombination")
                        }
                        grid[y][x] = pipeChar
                        changed = true
                    }

                }
            }
        } while (changed)

        return grid.map { String(it) }
    }

    fun hasConnection(grid: List<CharArray>, origin: Point2D, direction: Direction): Connection {
        fun isValid(point: Point2D): Boolean =
            point.y in grid.indices && point.x in grid[point.y].indices

        val (neighbor, connectingPipes) = when (direction) {
            Direction.UP -> origin + Point2D(0,-1) to "|F7"
            Direction.DOWN -> origin + Point2D(0,1) to "|JL"
            Direction.LEFT -> origin + Point2D(-1,0) to "-LF"
            Direction.RIGHT -> origin + Point2D(1,0) to "-7J"
        }

        if (!isValid(neighbor)) return Connection.NO

        val neighborChar = grid[neighbor.y][neighbor.x]

        if (neighborChar == '.') return Connection.UNKNOWN
        return if (neighborChar in connectingPipes) Connection.YES else Connection.NO
    }

    fun calculateCosts(grid: List<String>): Long {
        var costs = 0L

        for (y in grid.indices) {
            for (x in grid[y].indices) {
                val cell = grid[y][x]

                val baseCost = when (cell) {
                    '|' -> 2L
                    '-' -> 3L
                    'F' -> 5L
                    '7' -> 7L
                    'L' -> 11L
                    'J' -> 13L
                    else -> 0L
                }
                costs += baseCost * (1 + 1000 * x + y)
            }
        }
        return costs
    }

    enum class Connection {
        YES, NO, UNKNOWN
    }

    enum class Direction {
        UP, DOWN, LEFT, RIGHT
    }
}