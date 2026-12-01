package year2025.day03

import utils.println
import utils.readInput
import utils.timed
import utils.verifySolution

const val dir = "year2025/day03"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 357, ::part1)
    verifySolution(testInputPart2, 3121910778619, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Long {
    val joltages = input.map { findMaxJoltageD(2, it) }
    return joltages.sum()
}

fun part2(input: List<String>): Long {
    val joltages = input.map { findMaxJoltageD(12, it) }
    return joltages.sum()
}

fun findMaxJoltage(line: String): Int {
    val minMaxPosition = buildMap {
        repeat(10) {
            put(it.digitToChar(), MutablePair())
        }
    }
    line.toCharArray().forEachIndexed { p, c ->
        val minMax = minMaxPosition[c]!!
        if (minMax.first == -1) minMax.first = p
        else if (p < minMax.first) minMax.first = p

        if (minMax.last == -1) minMax.last = p
        else if (minMax.last < p) minMax.last = p
    }
    val firstDigitSuggestions = (0..9).reversed()

    for (firstDigitSuggestion in firstDigitSuggestions) {
        val firstDigitMinMax = minMaxPosition[firstDigitSuggestion.digitToChar()]!!
        val firstDigitPosition = firstDigitMinMax.first
        if (firstDigitPosition == -1) continue

        val secondDigit = (0..9).reversed().firstOrNull {
            val mm = minMaxPosition[it.digitToChar()]!!
            mm.first > firstDigitPosition || mm.last > firstDigitPosition
        }

        if (secondDigit != null) return firstDigitSuggestion * 10 + secondDigit
    }

    return -1
}

data class MutablePair(var first: Int = -1, var last: Int = -1)

fun findMaxJoltageD(numbersToPick: Int = 2, line: String): Long {
    val l = line.length
    val chars = line.toCharArray()
    val positions: MutableList<Pair<Int, Char>> = buildList {
        repeat(numbersToPick) {
            val idx = l - numbersToPick + it
            add(idx to chars[idx])
        }
    }.toMutableList()

    for (idx in positions.indices) {
        val position = positions[idx]
        val previous = if (idx == 0) null else positions[idx - 1]
        val previousPosition = previous?.first ?: -1

        val validRange = (previousPosition + 1..position.first)
        val maxInRange = validRange
            .map { it to chars[it] }
            .maxBy { it.second.digitToInt() }
        positions[idx] = maxInRange
    }

    return positions
        .map { it.second }
        .joinToString("")
        .toLong()
}