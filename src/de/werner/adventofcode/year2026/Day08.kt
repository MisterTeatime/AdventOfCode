package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*
import java.math.BigInteger

class Day08 {
    private val testInput = readInput("""2026\Day08_test""")
    private val input = readInput("""2026\Day08""")

    val name = "Day08"
    val expectedPart1 = "dceacbed"
    val expectedPart2 = "edebcaac"

    fun solvePart1(input: List<String> = this.input): String = timing {
        val seed = input[0].substringAfter(':').trim()
        val passwordStart = input[1].substringAfter(':').trim().toLong()
        val length = input[2].substringAfter(':').trim().toLong()

        findPassword(seed, passwordStart, length)
    }

    fun testPart1() = solvePart1(testInput)

    fun solvePart2(input: List<String> = this.input): String = timing {
        val seed = input[0].substringAfter(':').trim()
        val passwordStart = input[1].substringAfter(':').trim().toLong() + 100000000000000L
        val length = input[2].substringAfter(':').trim().toLong()

        findPassword(seed, passwordStart, length)
    }

    fun testPart2() = solvePart2(testInput)

    fun findPassword(seed: String, start: Long, length: Long): String {
        val characterCache = mutableMapOf<Long, Char>()

        fun findRound(seedLength: Long, position: Long): Int {
            val required = position - seedLength
            var low = 1L
            var high = required

            fun triangle(n: Long) =
                BigInteger.valueOf(n)
                    .multiply(BigInteger.valueOf(n + 1))
                    .divide(BigInteger.TWO)

            while (low < high) {
                val middle = low + (high - low) / 2

                if (triangle(middle) >= BigInteger.valueOf(required)) {
                    high = middle
                } else {
                    low = middle + 1
                }
            }
            return low.toInt()
        }

        fun findCharacter(position: Long): Char =
            characterCache.getOrPut(position) {
                if (position <= seed.length) {
                    seed[position.toInt() - 1]
                } else {
                    val round = findRound(seed.length.toLong(), position)
                    val roundLong = round.toLong()
                    val previousLength =
                        seed.length.toLong() + roundLong * (roundLong - 1) / 2
                    val offset = position - previousLength
                    val sourcePosition = 2L * roundLong - offset
                    findCharacter(sourcePosition)
                }
            }
        return (start until start + length)
            .map(::findCharacter)
            .joinToString("")
    }
}
