package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*
import java.math.BigDecimal

class Day07 {
    data class Point2DDouble(val x: Double, val y: Double) {
        operator fun plus(other: Point2DDouble) = Point2DDouble(x + other.x, y + other.y)
        operator fun minus(other: Point2DDouble) = Point2DDouble(x - other.x, y - other.y)

        fun format(): String {
            fun coordinate(value: Double) = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
            return "${coordinate(x)},${coordinate(y)}"
        }
    }

    private val testInput = readInput("""2026\Day07_test02""")
    private val input = readInput("""2026\Day07""")

    val name = "Day07"
    val expectedPart1 = "10185,13797"
    val expectedPart2 = "2,1"

    fun solvePart1(input: List<String> = this.input): String = timing {
        val descriptions = input.flatMap(::parseDescription)

        findPosition("SHOVEL", descriptions)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): String = timing {
        val descriptions = input
            .flatMap(::parseDescription)

        findPosition("X", descriptions)
    }

    fun testPart2() = solvePart2(testInput)

    fun parseDescription(input: String): List<Pair<String, Description>> {
        val tokens = input.split(' ')
        val id = tokens[0]
        val descriptions = mutableListOf<Pair<String, Description>>()

        fun parsePoint(token: String): Point2DDouble {
            val (x,y) = token.split(",")
            return Point2DDouble(x.toDouble(), y.toDouble())
        }

        when {
            "at" in tokens ->
                descriptions.add(id to Description.Direct(parsePoint(tokens[3])))
            "between" in tokens -> {
                descriptions.add(id to Description.Between(tokens[3], tokens[5]))
                descriptions.add(tokens[3] to Description.Aim(id, tokens[5]))
                descriptions.add(tokens[5] to Description.Aim(id, tokens[3]))
            }
            "from" in tokens -> {
                val delta = parsePoint(tokens[2])
                val reverseDelta = Point2DDouble(-delta.x, -delta.y)

                descriptions.add(id to Description.Offset(delta, tokens[4]))
                descriptions.add(tokens[4] to Description.Offset(reverseDelta, id))
            }

            else -> error("Unbekannte Beschreibung: $input")
        }

        return descriptions
    }

    data class OffsetGroup(
        val points: Map<String, Point2DDouble>,
        val absoluteOrigin: Point2DDouble?
    )

    fun buildOffsetGroups(descriptions: List<Pair<String, Description>>): List<OffsetGroup> {
        val knownPositions = mutableMapOf<String, Point2DDouble>()
        val pointIds = mutableSetOf<String>()
        val offsetsFrom = mutableMapOf<String, MutableList<Pair<String, Point2DDouble>>>()

        for ((id, description) in descriptions) {
            pointIds.add(id)
            when (description) {
                is Description.Direct -> knownPositions[id] = description.position
                is Description.Offset -> {
                    pointIds.add(description.ref)
                    offsetsFrom.getOrPut(description.ref) { mutableListOf() }
                        .add(id to description.delta)
                }
                is Description.Between -> {
                    pointIds.add(description.ref1)
                    pointIds.add(description.ref2)
                }
                is Description.Aim -> {
                    pointIds.add(description.midpoint)
                    pointIds.add(description.endpoint)
                }
            }
        }

        val groups = mutableListOf<OffsetGroup>()
        val grouped = mutableSetOf<String>()

        for (origin in knownPositions.keys + pointIds) {
            if (origin in grouped) continue

            val points = mutableMapOf(origin to Point2DDouble(0.0, 0.0))
            val pending = ArrayDeque<String>()
            pending.addLast(origin)
            grouped.add(origin)

            while (pending.isNotEmpty()) {
                val current = pending.removeFirst()
                val currentPosition = points.getValue(current)

                for ((next, delta) in offsetsFrom[current].orEmpty()) {
                    if (grouped.add(next)) {
                        points[next] = currentPosition + delta
                        pending.addLast(next)
                    }
                }
            }

            groups.add(OffsetGroup(points, knownPositions[origin]))
        }

        return groups
    }

    fun mergeGroups(
        offsetGroups: List<OffsetGroup>,
        descriptions: List<Pair<String, Description>>,
        target: String? = null
    ): List<OffsetGroup> {
        val groups = offsetGroups.toMutableList()

        fun merge(base: OffsetGroup, other: OffsetGroup, shift: Point2DDouble) {
            val points = base.points.toMutableMap()
            for ((id, position) in other.points) {
                points[id] = position + shift
            }
            val absoluteOrigin = base.absoluteOrigin
                ?: other.absoluteOrigin?.minus(shift)
            groups.remove(base)
            groups.remove(other)
            groups.add(OffsetGroup(points, absoluteOrigin))
        }

        val anchored = groups.filter { it.absoluteOrigin != null }
        if (anchored.isNotEmpty()) {
            var base = anchored.first()
            for (other in anchored.drop(1)) {
                val shift = other.absoluteOrigin!! - base.absoluteOrigin!!
                merge(base, other, shift)
                base = groups.last()
            }
        }

        var changed: Boolean
        do {
            if (groups.any { it.absoluteOrigin != null && target in it.points }) return groups
            changed = false
            val groupByPoint = mutableMapOf<String, OffsetGroup>()
            for (group in groups) {
                for (id in group.points.keys) {
                    groupByPoint[id] = group
                }
            }

            for ((id, description) in descriptions) {
                val (firstId, secondId) = when (description) {
                    is Description.Between -> description.ref1 to description.ref2
                    is Description.Aim -> description.midpoint to description.endpoint
                    else -> continue
                }
                val base = groupByPoint[firstId] ?: continue
                if (groupByPoint[secondId] != base) continue
                val other = groupByPoint[id] ?: continue
                if (base == other) continue

                val first = base.points.getValue(firstId)
                val second = base.points.getValue(secondId)
                val target = when (description) {
                    is Description.Between -> {
                        Point2DDouble((first.x + second.x) / 2, (first.y + second.y) / 2)
                    }
                    is Description.Aim -> first + (first - second)
                    else -> error("Unerwartete Beschreibung: $description")
                }

                val shift = target - other.points.getValue(id)
                merge(base, other, shift)
                changed = true
                break
            }

            if (!changed) {
                val groupIndices = groups.withIndex().associate { it.value to it.index }
                val midpointPairs = mutableMapOf<Pair<Int, Int>, MutableList<Pair<String, Description.Between>>>()

                for ((id, description) in descriptions) {
                    if (description !is Description.Between) continue
                    val firstGroup = groupByPoint.getValue(description.ref1)
                    val secondGroup = groupByPoint.getValue(description.ref2)
                    if (firstGroup == secondGroup) continue

                    val firstIndex = groupIndices.getValue(firstGroup)
                    val secondIndex = groupIndices.getValue(secondGroup)
                    val key = if (firstIndex < secondIndex) {
                        firstIndex to secondIndex
                    } else {
                        secondIndex to firstIndex
                    }

                    for ((otherId, otherDescription) in midpointPairs[key].orEmpty()) {
                        val base = groupByPoint.getValue(otherId)
                        val other = groupByPoint.getValue(id)
                        if (base == other) continue

                        val otherFirst = if (groupByPoint.getValue(otherDescription.ref1) == firstGroup) {
                            otherDescription.ref1
                        } else {
                            otherDescription.ref2
                        }
                        val otherSecond = if (otherFirst == otherDescription.ref1) {
                            otherDescription.ref2
                        } else {
                            otherDescription.ref1
                        }
                        val firstDelta = firstGroup.points.getValue(description.ref1) -
                            firstGroup.points.getValue(otherFirst)
                        val secondDelta = secondGroup.points.getValue(description.ref2) -
                            secondGroup.points.getValue(otherSecond)

                        val midpointDelta = Point2DDouble(
                            (firstDelta.x + secondDelta.x) / 2,
                            (firstDelta.y + secondDelta.y) / 2
                        )
                        val shift = base.points.getValue(otherId) + midpointDelta -
                            other.points.getValue(id)
                        merge(base, other, shift)
                        changed = true
                        break
                    }
                    if (changed) break
                    midpointPairs.getOrPut(key) { mutableListOf() }.add(id to description)
                }
            }
        } while (changed)

        return groups
    }

    fun findPosition(
        target: String,
        descriptions: List<Pair<String, Description>>
    ): String = Day07Equations.findPosition(target, descriptions)

    sealed interface Description {
        data class Direct(val position: Point2DDouble) : Description
        data class Offset(val delta: Point2DDouble, val ref: String) : Description
        data class Between(val ref1: String, val ref2: String) : Description
        data class Aim(val midpoint: String, val endpoint: String) : Description
    }
}