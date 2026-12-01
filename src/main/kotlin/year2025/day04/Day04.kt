package year2025.day04

import utils.ArrayGrid
import utils.Coordinate
import utils.map
import utils.mapIndexed
import utils.println
import utils.readInput
import utils.timed
import utils.toCharGrid
import utils.verifySolution

const val dir = "year2025/day04"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 13, ::part1)
    verifySolution(testInputPart2, 43, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Int {
    val grid = input.toCharGrid()
    val canMove = markMovableRolls(grid)
    return canMove
        .reduce(0) { count, ch, _ -> if (ch == 'x') count + 1 else count }
}

fun part2(input: List<String>): Int {
    var grid = input.toCharGrid()
    var previousMovable = 0
    while (true) {
        grid = markMovableRolls(grid)
        val movable = grid.reduce(0) { count, ch, _ -> if (ch == 'x') count + 1 else count }
        if (movable == previousMovable) break

        previousMovable = movable
    }
    return previousMovable
}

private fun markMovableRolls(grid: ArrayGrid<Char>): ArrayGrid<Char> {
    val gridNeighbours = grid.mapIndexed { row, column, ch ->
        val offsets = (-1..1).cartesianProduct(-1..1)
        offsets
            .filter { !(it.first == 0 && it.second == 0) } // Remove self
            .map { Coordinate.of(row + it.first, column + it.second) }
            .filter { it.withinBoundsOf(grid) }
            .map {
                if (grid.getValue(it) == '@')
                    1
                else
                    0
            }
            .sum()
    }
    return grid
        .mapIndexed { row, columns, ch ->
            val count = gridNeighbours.getValue(row, columns)
            if (ch == '@') {
                if (count < 4) 'x' else '@'
            } else {
                ch
            }
        }
}

fun IntRange.cartesianProduct(other: IntRange): List<Pair<Int, Int>> {
    return buildList {
        for (v1 in this@cartesianProduct) {
            for (v2 in other) {
                add(v1 to v2)
            }
        }
    }
}