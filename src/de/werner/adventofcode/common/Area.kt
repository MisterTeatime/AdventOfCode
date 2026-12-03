package de.werner.adventofcode.common

data class Area<T>(var points: List<MutableList<T>>) {
    fun at(p: Point2D): T? {
        return points.getOrElse(p.y) { listOf() }.getOrNull(p.x)
    }

    fun setValue(p: Point2D, v: T) {
        if (at(p) != null) points[p.y][p.x] = v
    }

    companion object Factory {
        fun toIntArea(input: List<String>): Area<Int> {
            return Area(input.map { it.map { ch -> ch.toString().toInt() }.toMutableList() })
        }

        fun toBinaryArea(input: List<String>, one: Char, zero: Char): Area<Int> {
            return Area(input.map {
                it.map { c ->
                    when (c) {
                        one -> 1
                        zero -> 0
                        else -> 0
                    }
                }.toMutableList()
            })
        }
    }
}
