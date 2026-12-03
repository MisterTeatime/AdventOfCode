package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*
import java.math.BigInteger

class Day03 {
    private val testInput = readInput("""2026\Day03_test""")
    private val input = readInput("""2026\Day03""")

    val name = "Day03"
    val expectedPart1 = 1L
    val expectedPart2 = 5L

    fun solvePart1(input: List<String> = this.input): Long = timing {
        // Convert each line of the input into a BigInteger where each '#' character is represented as a set bit.
        val rows = input.map { line ->
            line.indices.fold(BigInteger.ZERO) { bits, x ->
                if (line[x] == '#') bits.setBit(x) else bits
            }
        }

        countGridAlignedSquares(rows)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): Long = timing {
        // Convert each line of the input into a BigInteger where each '#' character is represented as a set bit.
        val rows = input.map { line ->
            line.indices.fold(BigInteger.ZERO) { bits, x ->
                if (line[x] == '#') bits.setBit(x) else bits
            }
        }

        countGridAlignedSquares(rows) + countRotatedSquares(rows)
    }

    fun testPart2() = solvePart2(testInput)

    fun countGridAlignedSquares(rows: List<BigInteger>): Long {
        var count = 0L

        for ((top, element) in rows.withIndex()) {
            for (bottom in top + 1 until rows.size) {
                val d = bottom - top
                val commonTrees = element.and(rows[bottom])

                count += commonTrees
                    .and(commonTrees.shiftRight(d))
                    .bitCount()
            }
        }

        return count
    }

    fun countRotatedSquares(rows: List<BigInteger>): Long {
        var count = 0L
        val trees = treePositions(rows)
        val treeSet = trees.toSet()

        for (i in trees.indices) {
            for (j in i + 1 until trees.size) {
                val p = trees[i]
                val q = trees[j]
                val dx = q.x - p.x
                val dy = q.y - p.y

                if (kotlin.math.abs(dx) <= kotlin.math.abs(dy)) continue

                val sumX = p.x + q.x
                val sumY = p.y + q.y

                val x1 = sumX - dy
                val y1 = sumY + dx
                val x2 = sumX + dy
                val y2 = sumY - dx

                if (x1 % 2 != 0 || y1 % 2 != 0 || x2 % 2 != 0 || y2 % 2 != 0) continue

                val corner1 = Point2D(x1 / 2, y1 / 2)
                val corner2 = Point2D(x2 / 2, y2 / 2)

                if (corner1 in treeSet && corner2 in treeSet) {
                    count++
                }
            }
        }

        return count
    }

    private fun treePositions(rows: List<BigInteger>): List<Point2D> =
        rows.flatMapIndexed { y, row ->
            (0 until row.bitLength()).mapNotNull { x ->
                if (row.testBit(x)) Point2D(x, y) else null
            }
        }
}