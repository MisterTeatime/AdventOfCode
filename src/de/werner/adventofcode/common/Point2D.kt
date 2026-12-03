package de.werner.adventofcode.common

import kotlin.math.absoluteValue

data class Point2D (val x: Int, val y: Int) {
    constructor(pair: Pair<Int, Int>): this(pair.first, pair.second)

    operator fun plus(inc: Point2D) = Point2D(x + inc.x, y + inc.y)
    operator fun minus(inc: Point2D) = Point2D(x - inc.x, y - inc.y)

    fun neighbors4(): List<Point2D> {
        val neighborPoints = listOf(Point2D(1,0), Point2D(0,1), Point2D(-1, 0), Point2D(0,-1))
        return neighborPoints.map { this + it }.sortedWith(Point2DComparator())
    }

    fun twoStepNeighbors(): List<Point2D> =
        listOf(Point2D(x - 2, y), Point2D(x + 2, y), Point2D(x, y - 2), Point2D(x, y + 2))

    fun neighbors8(): List<Point2D> {
        val neighborPoints = listOf(
            Point2D(1,0),
            Point2D(1,1),
            Point2D(0,1),
            Point2D(-1,1),
            Point2D(-1,0),
            Point2D(-1,-1),
            Point2D(0,-1),
            Point2D(1,-1)
        )
        return neighborPoints.map { this + it }.sortedWith(Point2DComparator())
    }

    fun neighbors4AndSelf(): List<Point2D> {
        val neighborPoints = neighbors4().toMutableList()
        neighborPoints.add(this)
        return neighborPoints.sortedWith(Point2DComparator())
    }

    fun neighbors8AndSelf(): List<Point2D> {
        val neighborPoints = neighbors8().toMutableList()
        neighborPoints.add(this)
        return neighborPoints.sortedWith(Point2DComparator())
    }

    fun distanceTo(other: Point2D) = (this.x - other.x).absoluteValue + (this.y - other.y).absoluteValue

    fun slopeTo(other: Point2D) = other - this

    class Point2DComparator: Comparator<Point2D> {
        override fun compare(p0: Point2D?, p1: Point2D?): Int {
            return if (p0 == null || p1 == null)
                0
            else {
                when {
                    (p0.y > p1.y) -> 1
                    (p0.y < p1.y) -> -1
                    else -> {
                        when {
                            (p0.x > p1.x) -> 1
                            (p0.x < p1.x) -> -1
                            else -> 0
                        }
                    }
                }
            }
        }
    }

}
