package de.werner.adventofcode.common

fun List<String>.at(point: Point2D): Char = this[point.y][point.x]

fun List<String>.isOnMap(point: Point2D): Boolean =
    point.x in this[0].indices && point.y in this.indices

/**
 * Splits the list at each divider. Consecutive dividers produce empty groups,
 * but a trailing divider does not. Groups are views backed by the original list.
 */
fun <T> List<T>.partitionGroups(divider: T): List<List<T>> {
    var startIndex = 0
    val result = mutableListOf<List<T>>()

    this.forEachIndexed { index, t ->
        if (t == divider) {
            result.add(this.subList(startIndex, index))
            startIndex = index + 1
        }
    }
    if (startIndex < this.size)
        result.add(this.subList(startIndex, this.size))
    return result
}