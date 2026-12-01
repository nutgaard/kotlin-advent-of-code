package year2025.day02

import utils.println
import utils.readInput
import utils.timed
import utils.verifySolution

const val dir = "year2025/day02"
const val debug = false
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 1227775554, ::part1)
    verifySolution(testInputPart2, 4174379265, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Long {
    validateNumber(100)
    val ranges = parseRanges(input.first())
    val nonValidNumbers = ranges
        .flatMap { it.toList() }
        .filter { !validateNumber(it) }
    return nonValidNumbers
        .fold(0L) { acc, i -> acc + i }
}

fun part2(input: List<String>): Long {
    validateNumber(100)
    val ranges = parseRanges(input.first())
    val nonValidNumbers = ranges
        .flatMap { it.toList() }
        .filter { !validateNumber2(it) }
    return nonValidNumbers
        .fold(0L) { acc, i -> acc + i }
}

fun parseRanges(line: String): List<LongRange> {
    return line
        .split(",")
        .map { it: String ->
            val (start: String, end: String) = it.split("-")
            start.toLong()..end.toLong()
        }
}

fun validateNumber(value: Long): Boolean {
    val str = value.toString()
    val l = str.length
    if (l % 2 == 1) return true


    val splitIdx = l shr 1
    val first = str.substring(0, splitIdx)
    val second = str.substring(splitIdx, l)

    val valid = first != second
    return valid
}

fun validateNumber2(value: Long): Boolean {
    val str = value.toString()
    val l = str.length
    val splitIdx = l shr 1

    val subs = buildList {
        repeat(splitIdx) { it ->
            add(str.substring(0, it + 1))
        }
    }

    if (debug) {
        val repeats = subs.map {
            val subL = it.length
            val repetitions = l / subL
            it.repeat(repetitions)
        }
        println(repeats)
    }

    return !subs.any {
        val subL = it.length
        val repetitions = l / subL
        it.repeat(repetitions) == str
    }
}