package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*
import java.util.PriorityQueue

class Day10 {
    private val testInput = readInput("""2026\Day10_test""")
    private val input = readInput("""2026\Day10""")

    val name = "Day10"
    val expectedPart1 = 48384L
    val expectedPart2 = 21L * 16L * 34L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        val regions = splitIntoRegions(input)
        regions.fold(1L) { acc, region ->
            acc * findMinimumInstructions(region)
        }
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing {
        val regions = splitIntoRegions(input)
        regions.fold(1L) { acc, region ->
            acc * findMinimumBroadcastInstructions(region)
        }
    }

    fun testPart2() = solvePart2(testInput)

    fun splitIntoRegions(input: List<String>): List<List<String>> = buildList {
        var region = mutableListOf<String>()

        for (line in input) {
            if (line.isBlank()) {
                add(region)
                region = mutableListOf()
            } else {
                region.add(line)
            }
        }
        if (region.isNotEmpty()) {
            add(region)
        }
    }

    fun findFeature(region: List<String>, feature: Char): Set<Point2D> = buildSet {
        for (y in region.indices) {
            for (x in region[y].indices) {
                if (region[y][x] == feature)
                    add(Point2D(x, y))
            }
        }
    }

    private fun isValid(region: List<String>, point: Point2D): Boolean =
        point.y in region.indices
                && point.x in region[point.y].indices
                && region[point.y][point.x] != '#'

    private fun findNeighbors(region: List<String>, origin: Point2D): List<Point2D> =
        listOf(
            origin + Point2D(0, -1),
            origin + Point2D(0, 1),
            origin + Point2D(-1, 0),
            origin + Point2D(1, 0)
        ).filter { isValid(region, it) }

    fun createDistanceTable(region: List<String>, starts: Set<Point2D>): Map<Point2D, Int> {
        val queue = ArrayDeque<Point2D>()
        val distances = mutableMapOf<Point2D, Int>()

        for (start in starts) {
            queue.add(start)
            distances[start] = 0
        }

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val nextDistance = distances.getValue(current) + 1

            for (neighbor in findNeighbors(region, current)) {
                if (neighbor !in distances) {
                    distances[neighbor] = nextDistance
                    queue.add(neighbor)
                }
            }
        }

        return distances
    }

    fun findShelterDistance(region: List<String>, start: Point2D): Int? {
        val queue = ArrayDeque<Point2D>()
        val distances = mutableMapOf<Point2D, Int>()

        queue.add(start)
        distances[start] = 0

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            for (neighbor in findNeighbors(region, current)) {
                if (neighbor !in distances) {
                    val distance = distances.getValue(current) + 1

                    if (region[neighbor.y][neighbor.x] == 'S')
                        return distance

                    distances[neighbor] = distance
                    queue.add(neighbor)
                }
            }
        }

        return null
    }

    fun findDistanceByBroadcast(region: List<String>, start: Set<Point2D>): Int? {
        data class SearchEntry(val state: Set<Point2D>, val instructionsUsed: Int, val estimatedTotal: Int)

        val shelters = findFeature(region, 'S')
        val distanceMap = createDistanceTable(region, shelters)
        val queue = PriorityQueue<SearchEntry>(compareBy { it.estimatedTotal })
        val distances = mutableMapOf<Set<Point2D>, Int>()
        val startedAt = System.nanoTime()
        var lastProgressAt = startedAt

        fun reportProgress(distance: Int, status: String) {
            val elapsedSeconds = (System.nanoTime() - startedAt) / 1_000_000_000
            println(
                "Broadcast: $status, instructions=$distance, visited=${distances.size}, " +
                        "queue=${queue.size}, elapsed=${elapsedSeconds}s"
            )
        }

        println("Broadcast: starting region with ${region.size} rows and ${start.size} robots")

        fun findNextStates(origin: Set<Point2D>): List<Set<Point2D>> {
            val directions = listOf(
                Point2D(0, -1),
                Point2D(0, 1),
                Point2D(-1, 0),
                Point2D(1, 0)
            )

            return directions.map { direction ->
                origin.map { robot ->
                    val next = robot + direction
                    if (isValid(region, next)) next else robot
                }.toSet()
            }
        }

        queue.add(SearchEntry(
            state = start,
            instructionsUsed = 0,
            estimatedTotal = start.maxOf { distanceMap.getValue(it) }
        ))
        distances[start] = 0

        while (queue.isNotEmpty()) {
            val current = queue.remove()

            if (current.instructionsUsed != distances.getValue(current.state))
                continue
            if (current.state.all { it in shelters }) {
                reportProgress(current.instructionsUsed, "shelters reached")
                return current.instructionsUsed
            }

            val now = System.nanoTime()
            if (now - lastProgressAt >= 5_000_000_000L) {
                reportProgress(current.instructionsUsed, "searching")
                lastProgressAt = now
            }

            for (next in findNextStates(current.state)) {
                val distance = current.instructionsUsed + 1

                if (next !in distances || distance < distances.getValue(next)) {
                    distances[next] = distance
                    queue.add(SearchEntry(
                        state = next,
                        instructionsUsed = distance,
                        estimatedTotal = distance + next.maxOf { distanceMap.getValue(it) }
                    ))
                }
            }
        }
        reportProgress(distances.values.maxOrNull() ?: 0, "no solution")
        return null
    }

    fun findMinimumInstructions(region: List<String>): Int {
        val robots = findFeature(region, '@')
        return robots.sumOf { robot ->
            checkNotNull(findShelterDistance(region, robot)) {
                "No shelter found for robot at $robot"
            }
        }
    }

    fun findMinimumBroadcastInstructions(region: List<String>): Int {
        val robots = findFeature(region, '@')
        return checkNotNull(findDistanceByBroadcast(region, robots)) {
            "No shelter found for state $robots"
        }
    }
}