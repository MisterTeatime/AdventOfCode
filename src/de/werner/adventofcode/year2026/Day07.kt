package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day07 {
    private val testInput = readInput("""2026\Day07_test""")
    private val input = readInput("""2026\Day07""")

    val name = "Day07"
    val expectedPart1 = "10185,13797"
    val expectedPart2 = ""

    fun solvePart1(input: List<String> = this.input): String = timing {
        val descriptions = input.flatMap(::parseDescription)

        val point = findPosition("SHOVEL", descriptions)
        "${point.x},${point.y}"
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): String = timing {
        val descriptions = input.flatMap(::parseDescription)

        val point = findPosition("X", descriptions)
        "${point.x},${point.y}"
    }

    fun testPart2() = solvePart2(testInput)

    fun parseDescription(input: String): List<Pair<String, Description>> {
        val tokens = input.split(' ')
        val id = tokens[0]
        val descriptions = mutableListOf<Pair<String, Description>>()

        fun parsePoint(token: String): Point2D {
            val (x,y) = token.split(",")
            return Point2D(x.toInt(), y.toInt())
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
                val reverseDelta = Point2D(-delta.x, -delta.y)

                descriptions.add(id to Description.Offset(delta, tokens[4]))
                descriptions.add(tokens[4] to Description.Offset(reverseDelta, id))
            }

            else -> error("Unbekannte Beschreibung: $input")
        }

        return descriptions
    }

    fun findPosition(
        target: String,
        descriptions: List<Pair<String, Description>>
    ): Point2D {
        val positions = mutableMapOf<String, Point2D>()
        val resolving = mutableSetOf<String>()

        fun resolve(id: String): Point2D? {
            fun getDescriptions(id: String): List<Description> {
                return descriptions.filter { it.first == id }.map { it.second }
            }

            positions[id]?.let { return it }

            if (!resolving.add(id)) return null

            try {
                for (description in getDescriptions(id)) {
                    val position = when (description) {
                        is Description.Direct -> description.position
                        is Description.Offset -> resolve(description.ref)?.let { reference ->
                            reference + description.delta
                        }
                        is Description.Between -> {
                            val a = resolve(description.ref1)
                            val b = resolve(description.ref2)

                            if (a == null || b == null) {
                                null
                            } else {
                                val sumX = a.x + b.x
                                val sumY = a.y + b.y

                                require(sumX % 2 == 0 && sumY % 2 == 0) {
                                    "Mittelpunkt von $id ist nicht ganzzahlig"
                                }
                                Point2D(sumX / 2, sumY / 2)
                            }
                        }
                        is Description.Aim -> {
                            val m = resolve(description.midpoint)
                            val a = resolve(description.endpoint)

                            if (a == null || m == null) {
                                null
                            } else {
                                m + (m - a)
                            }
                        }
                    }
                    if (position != null) {
                        positions[id] = position
                        return position
                    }
                }
                return null
            } finally {
                resolving.remove(id)
            }
        }
        return resolve(target) ?: error("Position für $target konnte nicht gefunden werden")
    }

    sealed interface Description {
        data class Direct(val position: Point2D) : Description
        data class Offset(val delta: Point2D, val ref: String) : Description
        data class Between(val ref1: String, val ref2: String) : Description
        data class Aim(val midpoint: String, val endpoint: String) : Description
    }
}