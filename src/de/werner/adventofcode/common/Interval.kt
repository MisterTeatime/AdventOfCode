package de.werner.adventofcode.common

/** Ein geschlossenes Intervall, das beide Grenzen einschließt. */
data class Interval<T : Comparable<T>>(val start: T, val end: T) {
    init {
        require(start <= end) { "Die untere Intervallgrenze muss höchstens der oberen entsprechen" }
    }

    operator fun contains(value: T): Boolean = value >= start && value <= end

    fun overlaps(other: Interval<T>): Boolean = start <= other.end && other.start <= end
}

/**
 * Fasst überlappende Intervalle zusammen. Die optionale Nachbarschaftsprüfung
 * erhält die obere Grenze des linken und die untere Grenze des rechten Intervalls.
 */
fun <T : Comparable<T>> mergeIntervals(
    intervals: Iterable<Interval<T>>,
    areAdjacent: (T, T) -> Boolean = { _, _ -> false }
): List<Interval<T>> {
    val merged = mutableListOf<Interval<T>>()
    for (interval in intervals.sortedBy { it.start }) {
        val last = merged.lastOrNull()
        if (last != null && (last.overlaps(interval) || areAdjacent(last.end, interval.start))) {
            merged[merged.lastIndex] = Interval(last.start, maxOf(last.end, interval.end))
        } else {
            merged.add(interval)
        }
    }
    return merged
}
