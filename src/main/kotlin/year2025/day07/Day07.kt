package year2025.day07

import utils.*

const val dir = "year2025/day07"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 21, ::part1)
    verifySolution(testInputPart2, 40, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Int {
    val grid = input.toCharGrid()
    val height = grid.dimension.height
    val startingPosition = grid.findCoordinate { it == 'S' } ?: error("Could not find starting position")

    var beams = setOf(startingPosition.down())
    var splitCount = 0

    repeat(height - 2) {
        beams = buildSet {
            for (beam in beams) {
                val nextPosition = beam.down()
                if (grid.getValue(nextPosition) == '^') {
                    add(nextPosition.left())
                    add(nextPosition.right())
                    splitCount++
                } else {
                    add(nextPosition)
                }
            }
        }
    }

    return splitCount
}

fun part2(input: List<String>): Long {
    val grid = input.toCharGrid()
    val height = grid.dimension.height
    val startingPosition = grid.findCoordinate { it == 'S' } ?: error("Could not find starting position")

    var timelinesCount = mapOf(startingPosition.down() to 1L)

    repeat(height - 2) {
        timelinesCount = buildMap {
            for ((position, count) in timelinesCount) {
                val nextPosition = position.down()
                if (grid.getValue(nextPosition) == '^') {
                    merge(nextPosition.left(), count) { a, b -> a + b }
                    merge(nextPosition.right(), count) { a, b -> a + b }
                } else {
                    merge(nextPosition, count) { a, b -> a + b}
                }
            }
        }
    }

    return timelinesCount.values.sum()
}