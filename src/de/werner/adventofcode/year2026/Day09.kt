package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day09 {
    private val testInput = readInput("""2026\Day09_test""")
    private val input = readInput("""2026\Day09""")

    val name = "Day09"
    val expectedPart1 = 1853455L
    val expectedPart2 = 2663193L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val fixedGrid = fixGrid(input)
        calculateCosts(fixedGrid)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing {
        val fixedGrid = fixGrid(input)
        val completeGrid = completeGrid(fixedGrid) ?: error("Failed to complete grid")

        calculateCosts(completeGrid)
    }

    fun testPart2() = solvePart2(testInput)

    fun fixGrid(input: List<String>): List<String> {

        val grid = input.map { it.toCharArray() }

        var changed: Boolean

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

    private class SearchProgress {
        val startedAt = System.nanoTime()
        var lastReportedAt = startedAt
        var attempts = 0L
        var fewestOpen = Int.MAX_VALUE
        var partialRings = 0L
    }

    fun completeGrid(grid: List<String>): List<String>? {
        val progress = SearchProgress()
        val result = completeGrid(grid, progress, 0)
        val elapsedSeconds = (System.nanoTime() - progress.startedAt) / 1_000_000_000
        println(
            "Suche ${if (result == null) "erfolglos" else "abgeschlossen"}: " +
                "${progress.attempts} Suchaufrufe, ${progress.partialRings} Teilringe verworfen, ${elapsedSeconds}s"
        )
        return result
    }

    private fun completeGrid(grid: List<String>, progress: SearchProgress, depth: Int): List<String>? {
        progress.attempts++

        val charGrid = grid.map { it.toCharArray() }
        val candidates = mutableMapOf<Point2D, Map<Direction, Connection>>()

        val traceDirections = mapOf(
            '|' to setOf(Direction.UP, Direction.DOWN),
            '-' to setOf(Direction.LEFT, Direction.RIGHT),
            'L' to setOf(Direction.UP, Direction.RIGHT),
            'F' to setOf(Direction.RIGHT, Direction.DOWN),
            '7' to setOf(Direction.DOWN, Direction.LEFT),
            'J' to setOf(Direction.LEFT, Direction.UP)
        )

        fun hasClosedPartialRing(): Boolean {
            val visited = mutableSetOf<Point2D>()

            for (y in charGrid.indices) {
                for (x in charGrid[y].indices) {
                    if (charGrid[y][x] !in traceDirections) continue

                    val start = Point2D(x, y)
                    if (start in visited) continue
                    var current = start
                    var predecessor: Point2D? = null

                    while (true) {
                        if (current == start && predecessor != null) return true
                        if (!visited.add(current)) break

                        val directions = traceDirections.getValue(charGrid[current.y][current.x])
                        var target: Point2D? = null
                        for (direction in directions) {
                            val neighbor = current + when (direction) {
                                Direction.UP -> Point2D(0, -1)
                                Direction.DOWN -> Point2D(0, 1)
                                Direction.LEFT -> Point2D(-1, 0)
                                Direction.RIGHT -> Point2D(1, 0)
                            }
                            if (neighbor != predecessor &&
                                hasConnection(charGrid, current, direction) == Connection.YES
                            ) {
                                target = neighbor
                                break
                            }
                        }
                        if (target == null) break
                        predecessor = current
                        current = target
                    }
                }
            }
            return false
        }

        fun evaluateGrid(): Boolean? {
            val traces = mutableMapOf<Point2D, Map<Direction, Connection>>()
            val visited = mutableSetOf<Point2D>()

            //Ist das Grid vollständig ausgefüllt?
            if (grid.any { row -> '.' in row }) {
                if (hasClosedPartialRing()) {
                    progress.partialRings++
                    return false
                }
                return null
            }

            for (y in charGrid.indices) {
                for (x in charGrid[y].indices) {
                    if (charGrid[y][x] == '.' || charGrid[y][x] == '#') continue

                    val point = Point2D(x, y)
                    traces[point] = Direction.entries.associateWith {
                        hasConnection(charGrid, point, it)
                    }
                }
            }

            val start = traces.keys.first()
            var current = start
            var predecessor: Point2D? = null

            do {
                visited.add(current)
                val neighbors = traces[current]!!
                    .filterValues { it == Connection.YES }
                    .keys
                    .map { direction ->
                        current + when (direction) {
                            Direction.UP -> Point2D(0, -1)
                            Direction.DOWN -> Point2D(0, 1)
                            Direction.LEFT -> Point2D(-1, 0)
                            Direction.RIGHT -> Point2D(1, 0)
                        }
                    }
                val target = neighbors.first { it != predecessor }
                predecessor = current
                current = target
            } while (current != start)

            return visited.size == traces.size
        }

        val evaluation = evaluateGrid()

        if (evaluation != null && grid.none { row -> '.' in row }) progress.fewestOpen = 0
        if (evaluation == true) return grid
        if (evaluation == false) return null

        for (y in charGrid.indices) {
            for (x in charGrid[y].indices) {
                if (charGrid[y][x] != '.') continue

                val point = Point2D(x, y)
                candidates[point] = Direction.entries.associateWith {
                    hasConnection(charGrid, point, it)
                }
            }
        }

        val traceCandidates = candidates.mapValues { (_, connections) ->
            traceDirections.filter { (_, directions) ->
                connections.all { (direction, connection) ->
                    when (connection) {
                        Connection.YES -> direction in directions
                        Connection.NO -> direction !in directions
                        Connection.UNKNOWN -> true
                    }
                }
            }.keys.joinToString("")
        }

        val nextCandidate = traceCandidates.minByOrNull { it.value.length }
        progress.fewestOpen = minOf(progress.fewestOpen, traceCandidates.size)
        val now = System.nanoTime()
        if (progress.attempts == 1L || now - progress.lastReportedAt >= 5_000_000_000L) {
            val elapsedSeconds = (now - progress.startedAt) / 1_000_000_000
            println(
                "Suche: ${elapsedSeconds}s, ${progress.attempts} Aufrufe, Tiefe $depth, " +
                    "${traceCandidates.size} offene Stellen (bisher mindestens ${progress.fewestOpen}), " +
                    "${nextCandidate!!.value.length} Möglichkeiten am gewählten Punkt, " +
                    "${progress.partialRings} Teilringe verworfen"
            )
            progress.lastReportedAt = now
        }

        for (trace in nextCandidate!!.value) {
            val guess = charGrid.map { it.copyOf() }
            guess[nextCandidate.key.y][nextCandidate.key.x] = trace

            val fixedGuess = fixGrid(guess.map { String(it) })
            val completedGuess = completeGrid(fixedGuess, progress, depth + 1)
            if (completedGuess != null) return completedGuess
        }
        return null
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