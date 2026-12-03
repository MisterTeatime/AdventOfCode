package de.werner.adventofcode.common

import java.io.File
import java.math.BigInteger
import java.security.MessageDigest

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = File("data", "$name.txt").readLines()

/**
 * Converts string to md5 hash.
 */
fun String.md5(): String = BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
    .toString(16)
    .padStart(32, '0')

typealias Graph = Map<String, List<String>>
typealias Path = List<String>
typealias Fold = Pair<Char, Int>

fun Any?.println() = println(this)

fun <T>timing(block: () -> T): T {
    val start = System.currentTimeMillis()
    try {
        return block.invoke()
    } finally {
        val end = System.currentTimeMillis()
        println("Execution Time: ${end - start} ms".blue())
    }
}