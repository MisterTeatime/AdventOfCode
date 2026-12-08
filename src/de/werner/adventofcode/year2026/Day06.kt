package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*
import kotlin.collections.set

class Day06 {
    private val testInput = readInput("""2026\Day06_test""")
    private val input = readInput("""2026\Day06""")

    val name = "Day06"
    val expectedPart1 = 6L
    val expectedPart2 = "12,22"

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val grid = parseGraph(input)

        val queue = ArrayDeque<Int>()
        val distances = mutableMapOf<Int, Int>()

        queue.addAll(grid.filter { it.value.size < 4 }.keys)
        for (id in queue) {
            distances[id] = 0
        }

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            for (neighbor in grid.getValue(current)) {
                if (neighbor !in distances) {
                    distances[neighbor] = distances[current]!! + 1
                    queue.add(neighbor)
                }
            }
        }

        distances.maxBy { it.value }.key.toLong()
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): String = timing {
        val graph = parseGraph(input)

        val point = findCoordinates(graph, 2026, listOf(
            1 to Point2D(47, 30),
            2 to Point2D(29, 59),
            3 to Point2D(56, 35)
        ))
        "${point.x},${point.y}"
    }

    fun testPart2(): String {
        val graph = parseGraph(testInput)

        val point = findCoordinates(graph, 7, listOf(
            1 to Point2D(11, 20),
            2 to Point2D(10, 22),
            3 to Point2D(12, 20)
        ))
        return "${point.x},${point.y}"
    }

    private fun parseGraph(input: List<String>): Map<Int, MutableSet<Int>> {
        val graph = mutableMapOf<Int, MutableSet<Int>>()

        for (line in input) {
            val (idText, neighboursText) = line.split('-', limit = 2)
            val id = idText.trim().toInt()
            val neighbours = neighboursText.split(',').map { it.trim().toInt() }

            for (neighbour in neighbours) {
                graph.getOrPut(id) { mutableSetOf() }.add(neighbour)
                graph.getOrPut(neighbour) { mutableSetOf() }.add(id)
            }
        }

        return graph
    }

    private fun findCoordinates(
        grid: Map<Int, Set<Int>>,
        targetId: Int,
        anchors: List<Pair<Int, Point2D>>
    ): Point2D
    {
        val ids = anchors.map { it.first } + targetId

        val transforms: List<(Point2D) -> Point2D> = listOf(
            { p -> Point2D( p.x, p.y) },
            { p -> Point2D( p.x, -p.y) },
            { p -> Point2D( -p.x, p.y) },
            { p -> Point2D( -p.x, -p.y) },
            { p -> Point2D( p.y, p.x) },
            { p -> Point2D( p.y, -p.x) },
            { p -> Point2D( -p.y, p.x) },
            { p -> Point2D( -p.y, -p.x) }
        )
        val coordinates = mutableMapOf<Int, Point2D>()

        val cornerA = grid.entries.first { it.value.size == 2 }.key
        val distancesA = distancesFrom(grid, cornerA)

        val cornerB = grid.entries
            .filter { it.value.size == 2 && it.key != cornerA }
            .minBy { distancesA.getValue(it.key) }
            .key

        val sideLength = distancesA.getValue(cornerB)

        val distancesB = distancesFrom(grid, cornerB)

        for (id in ids) {
            val dA = distancesA.getValue(id)
            val dB = distancesB.getValue(id)

            val coords = Point2D(
                (dA - dB + sideLength) / 2,
                (dA + dB - sideLength) / 2
            )

            coordinates[id] = coords
        }

        // Apply transforms to find the correct orientation of the coordinates
        val (firstAnchorId, firstAnchorTarget) = anchors.first()

        for (transform in transforms) {
            val offset = firstAnchorTarget -
                    transform(coordinates.getValue(firstAnchorId))

            if (anchors.all { (id, target) ->
                transform(coordinates.getValue(id)) + offset == target
                }) {
                return transform(coordinates.getValue(targetId)) + offset
            }
        }
        throw IllegalArgumentException("No valid transform found for the given anchors and targetId")
    }

    private fun distancesFrom(
        grid: Map<Int, Set<Int>>,
        start: Int
    ): Map<Int, Int> {
        val queue = ArrayDeque<Int>()
        val distances = mutableMapOf<Int, Int>()

        queue.add(start)
        distances[start] = 0

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            for (neighbor in grid.getValue(current)) {
                if (neighbor !in distances) {
                    distances[neighbor] = distances[current]!! + 1
                    queue.add(neighbor)
                }
            }
        }

        return distances
    }
}