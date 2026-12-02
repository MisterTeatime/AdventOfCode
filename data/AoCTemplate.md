# AOC Template für Intellij IDEA

## Code

```kotlin
package de.werner.adventofcode.year2026

import de.werner.adventofcode.common.*

class Day${DayNumber} {
    private val testInput = readInput("""2026\Day${DayNumber}_test""")
    private val input = readInput("""2026\Day${DayNumber}""")

    val expectedPart1 = 1L
    val expectedPart2 = 1L

    fun solvePart1(input: List<String> = this.input): Long = timing { input.size.toLong() }
    
    fun testPart1() = solvePart1(testInput)
    
    fun solvePart2(input: List<String> = this.input): Long = timing { input.size.toLong() }
    
    fun testPart2() = solvePart2(testInput)
}
```

## Weitere Einstellungen

- Name: ``AoCTemplate``
- Extension: ``.kt``
- File name: ``Day${DayNumber}``