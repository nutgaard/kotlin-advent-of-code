package year2025.day06

import utils.ArrayGrid
import utils.println
import utils.readInput
import utils.timed
import utils.transpose
import utils.verifySolution

const val dir = "year2025/day06"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 4277556, ::part1)
    verifySolution(testInputPart2, 3263827, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Long {
    val columns = input
        .map { it.trim().split(Regex(" +")).toTypedArray() }
        .toTypedArray()
    val grid = ArrayGrid(columns).transpose().grid

    val results = grid.map { row ->
        val operator = row.last()
        val first = row.first().toLong()
        val elements = row.drop(1).dropLast(1).map { it.toLong() }

        elements.fold(first) { acc, lng ->
            if (operator == "+") acc + lng
            else acc * lng
        }
    }

    return results.sum()
}

fun part2(input: List<String>): Long {
    val len = input.size
    val parts = input.first().trim().split(Regex(" +")).size

    var columnIdx = 0
    val endReach = mutableMapOf<Int, Boolean>()
    var column = 0
    val rows = Array(len) {
        Array(parts) {
            ""
        }
    }
    var sum = 0L
    while (endReach.size < len) {
        for (r in 0 until len) {
            val line = input[r]
            if (columnIdx >= line.length) {
                endReach[r] = true
                continue
            }

            val ch = line[columnIdx]
            if (ch == ' ') {
                val everyColumnsIsSpace = input.all { it[columnIdx] == ' ' }
                if (everyColumnsIsSpace) {
                    column++
                    break
                }
            }

            var row = rows[r]
            val value = row[column]


            row[column] = value + ch
            rows[r] = row
        }
        columnIdx++
    }

    for (pId in rows.first().indices) {
        val operator = rows.last()[pId].trim()
        val elements = (0 until len - 1).map { rows[it][pId] }
        val maxLength = elements.maxOf { it.length }
        val shiftedElements = Array(elements.size) { "" }

        for (j in 0 until maxLength) {
            for (i in elements.indices) {
                val ch = elements[i][j]
                shiftedElements[j] = shiftedElements[j] + ch
            }
        }

        val first = shiftedElements.first().trim().toLong()
        val result = shiftedElements
            .drop(1)
            .filter { it.isNotBlank() }
            .map { it.trim().toLong() }
            .fold(first) { acc, lng ->
                if (operator == "+") acc + lng
                else acc * lng
            }
        sum += result
    }

    return sum
}