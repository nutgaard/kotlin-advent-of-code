package year2025.day01

import utils.println
import utils.readInput
import utils.timed
import utils.verifySolution

const val dir = "year2025/day01"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 3, ::part1)
    verifySolution(testInputPart2, 6, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Int {
    var dial = 50
    var zeroCount = 0
    for (line in input) {
        val sign = if (line.startsWith("L")) -1 else 1
        val value = line.replaceFirstChar { "" }.toInt()

        dial += sign * value
        while (dial > 99) dial -= 100
        while (dial < 0) dial += 100
        if (dial == 0) zeroCount++
    }
    return zeroCount
}

fun part2(input: List<String>): Int {
    var dial = 50
    var zeroCount = 0
    for (line in input) {
        val sign = if (line.startsWith("L")) -1 else 1
        val value = line.replaceFirstChar { "" }.toInt()

        repeat(value) {
            dial += sign
            while (dial > 99) dial -= 100
            while (dial < 0) dial += 100
            if (dial == 0) zeroCount++
        }
    }
    return zeroCount
}