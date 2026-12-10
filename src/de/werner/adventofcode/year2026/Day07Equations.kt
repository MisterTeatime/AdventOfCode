package de.werner.adventofcode.year2026

import java.math.BigDecimal
import java.math.BigInteger

internal object Day07Equations {
    private data class Fraction private constructor(val numerator: BigInteger, val denominator: BigInteger) {
        val isZero get() = numerator == BigInteger.ZERO

        operator fun plus(other: Fraction) =
            of(numerator * other.denominator + other.numerator * denominator, denominator * other.denominator)

        operator fun minus(other: Fraction) =
            of(numerator * other.denominator - other.numerator * denominator, denominator * other.denominator)

        operator fun times(other: Fraction) =
            of(numerator * other.numerator, denominator * other.denominator)

        operator fun div(other: Fraction): Fraction {
            require(!other.isZero) { "Division durch null" }
            return of(numerator * other.denominator, denominator * other.numerator)
        }

        fun format(): String {
            val value = BigDecimal(numerator).divide(BigDecimal(denominator)).stripTrailingZeros()
            return value.toPlainString()
        }

        companion object {
            val ZERO = Fraction(BigInteger.ZERO, BigInteger.ONE)
            fun integer(value: Long) = of(BigInteger.valueOf(value), BigInteger.ONE)

            fun decimal(value: Double): Fraction {
                require(value.isFinite()) { "Ungültige Koordinate: $value" }
                val decimal = BigDecimal.valueOf(value)
                val scale = decimal.scale()
                return if (scale >= 0) {
                    of(decimal.unscaledValue(), BigInteger.TEN.pow(scale))
                } else {
                    of(decimal.unscaledValue() * BigInteger.TEN.pow(-scale), BigInteger.ONE)
                }
            }

            private fun of(numerator: BigInteger, denominator: BigInteger): Fraction {
                require(denominator != BigInteger.ZERO) { "Nenner darf nicht null sein" }
                if (numerator == BigInteger.ZERO) return ZERO
                val divisor = numerator.gcd(denominator)
                val sign = BigInteger.valueOf(denominator.signum().toLong())
                return Fraction(numerator / divisor * sign, denominator.abs() / divisor)
            }
        }
    }

    private data class Equation(
        val coefficients: MutableMap<Int, Fraction>,
        var x: Fraction,
        var y: Fraction
    ) {
        fun add(column: Int, value: Long) {
            val result = (coefficients[column] ?: Fraction.ZERO) + Fraction.integer(value)
            if (result.isZero) coefficients.remove(column) else coefficients[column] = result
        }

        fun divideBy(pivot: Fraction) {
            coefficients.replaceAll { _, value -> value / pivot }
            x /= pivot
            y /= pivot
        }

        fun subtract(other: Equation, factor: Fraction) {
            for ((column, value) in other.coefficients) {
                val result = (coefficients[column] ?: Fraction.ZERO) - factor * value
                if (result.isZero) coefficients.remove(column) else coefficients[column] = result
            }
            x -= factor * other.x
            y -= factor * other.y
        }
    }

    fun findPosition(target: String, descriptions: List<Pair<String, Day07.Description>>): String {
        val ids = buildSet {
            add(target)
            for ((id, description) in descriptions) {
                add(id)
                when (description) {
                    is Day07.Description.Direct -> Unit
                    is Day07.Description.Offset -> add(description.ref)
                    is Day07.Description.Between -> {
                        add(description.ref1)
                        add(description.ref2)
                    }
                    is Day07.Description.Aim -> {
                        add(description.midpoint)
                        add(description.endpoint)
                    }
                }
            }
        }.sorted()
        val columns = ids.withIndex().associate { it.value to it.index }
        val rows = descriptions.map { (id, description) ->
            val equation = Equation(mutableMapOf(), Fraction.ZERO, Fraction.ZERO)
            when (description) {
                is Day07.Description.Direct -> {
                    equation.add(columns.getValue(id), 1)
                    equation.x = Fraction.decimal(description.position.x)
                    equation.y = Fraction.decimal(description.position.y)
                }
                is Day07.Description.Offset -> {
                    equation.add(columns.getValue(id), 1)
                    equation.add(columns.getValue(description.ref), -1)
                    equation.x = Fraction.decimal(description.delta.x)
                    equation.y = Fraction.decimal(description.delta.y)
                }
                is Day07.Description.Between -> {
                    equation.add(columns.getValue(id), 2)
                    equation.add(columns.getValue(description.ref1), -1)
                    equation.add(columns.getValue(description.ref2), -1)
                }
                is Day07.Description.Aim -> {
                    equation.add(columns.getValue(id), 1)
                    equation.add(columns.getValue(description.midpoint), -2)
                    equation.add(columns.getValue(description.endpoint), 1)
                }
            }
            equation
        }.toMutableList()

        val pivotColumns = mutableListOf<Int>()
        var pivotRow = 0
        for (column in ids.indices) {
            val candidate = (pivotRow until rows.size)
                .filter { rows[it].coefficients.containsKey(column) }
                .minByOrNull { rows[it].coefficients.size } ?: continue
            val previous = rows[pivotRow]
            rows[pivotRow] = rows[candidate]
            rows[candidate] = previous
            val pivot = rows[pivotRow].coefficients.getValue(column)
            rows[pivotRow].divideBy(pivot)
            for (i in pivotRow + 1 until rows.size) {
                val factor = rows[i].coefficients[column] ?: continue
                rows[i].subtract(rows[pivotRow], factor)
            }
            pivotColumns.add(column)
            pivotRow++
            if (pivotRow == rows.size) break
        }

        for (row in rows.drop(pivotRow)) {
            check(!row.coefficients.isEmpty() || (row.x.isZero && row.y.isZero)) {
                "Widersprüchliche Positionsbeschreibungen"
            }
        }

        for (i in pivotColumns.indices.reversed()) {
            val column = pivotColumns[i]
            for (j in 0 until i) {
                val factor = rows[j].coefficients[column] ?: continue
                rows[j].subtract(rows[i], factor)
            }
        }

        val targetColumn = columns.getValue(target)
        val targetRowIndex = pivotColumns.indexOf(targetColumn)
        check(targetRowIndex >= 0) { "Position für $target ist nicht eindeutig bestimmbar" }
        val row = rows[targetRowIndex]
        check(row.coefficients.keys.all { it == targetColumn }) {
            "Position für $target ist nicht eindeutig bestimmbar"
        }
        return "${row.x.format()},${row.y.format()}"
    }
}
