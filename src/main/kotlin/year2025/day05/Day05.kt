package year2025.day05

import utils.println
import utils.readInput
import utils.timed
import utils.verifySolution

const val dir = "year2025/day05"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 3, ::part1)
    verifySolution(testInputPart2, 14, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Int {
    val inventory = Inventory.parse(input)
    return inventory.ingredients
        .count { inventory.isFresh(it) }
}

fun part2(input: List<String>): Long {
    val inventory = Inventory.parse(input)
    return inventory.freshRanges
        .sumOf { it.last - it.first + 1 }
}

data class Inventory(
    val freshRanges: List<LongRange>,
    val ingredients: List<Long>,
) {
    companion object {
        fun parse(data: List<String>): Inventory {
            val ranges = data
                .takeWhile { it.isNotBlank() }
                .map {
                    val (start, end) = it.split("-")
                    start.toLong()..end.toLong()
                }
                .mergeOverlapping()
            val ingredients = data
                .dropWhile { it.isNotBlank() }
                .drop(1)
                .map { it.toLong() }

            return Inventory(ranges, ingredients)
        }
    }

    fun isFresh(id: Long): Boolean {
        return freshRanges.any { range ->
            id in range
        }
    }
}

fun List<LongRange>.mergeOverlapping(): List<LongRange> {
    if (this.isEmpty()) return emptyList()

    val sorted = this.sortedWith(compareBy<LongRange> { it.first }.thenBy { it.last })

    var currStart = sorted[0].first
    var currEnd = sorted[0].last

    return buildList {
        for (i in 1 until sorted.size) {
            val element = sorted[i]

            val touchesOrOverlaps = element.first <= currEnd + 1L
            if (touchesOrOverlaps) {
                if (element.last > currEnd) {
                    currEnd = element.last
                }
            } else {
                add(currStart..currEnd)
                currStart = element.first
                currEnd = element.last
            }
        }

        add(currStart..currEnd)
    }
}