package year2025.day09

import utils.*
import java.util.*
import kotlin.math.max
import kotlin.math.min

const val dir = "year2025/day09"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 50, ::part1)
    verifySolution(testInputPart2, 24, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Long {
    val redTiles = input.map { line ->
        val (x, y) = line.split(',').map { it.toInt() }
        Coordinate.of(y, x)
    }
    val corners = redTiles.combinations()
        .map { (first, second) ->
            val minX = min(first.column, second.column)
            val maxX = max(first.column, second.column)
            val minY = min(first.row, second.row)
            val maxY = max(first.row, second.row)

            val Xdiff = 1 + maxX - minX
            val Ydiff = 1 + maxY - minY

            Triple(first, second, Xdiff * Ydiff)
        }

    return corners.maxBy { it.third }.third
}

fun part2(input: List<String>): Long {
    val redTiles = input.map { line ->
        val (x, y) = line.split(',').map { it.toLong() }
        Coordinate.of(y, x)
    }

    // The red tiles outline an axis-aligned loop with green tiles along the edges and inside.
    // For each row we capture the leftmost and rightmost columns that are part of that loop.
    // With these bounds we can check if a rectangle between two red corners stays inside the loop.
    val rowLimits = rowLimitSweep(redTiles)
    val minRow = rowLimits.minRow
    val leftBoundaryTable = SparseTable(rowLimits.leftBound) { a, b -> max(a, b) }   // furthest-right among left edges in the span
    val rightBoundaryTable = SparseTable(rowLimits.rightBound) { a, b -> min(a, b) } // furthest-left among right edges in the span

    var bestArea = 0L
    for (i in redTiles.indices) {
        val first = redTiles[i]
        for (j in i + 1 until redTiles.size) {
            val second = redTiles[j]
            if (first.row == second.row || first.column == second.column) continue

            val rowStart = min(first.row, second.row).toInt()
            val rowEnd = max(first.row, second.row).toInt()
            val colStart = min(first.column, second.column)
            val colEnd = max(first.column, second.column)

            val idxStart = rowStart - minRow.toInt()
            val idxEnd = rowEnd - minRow.toInt()

            val maxLeftBound = leftBoundaryTable.query(idxStart, idxEnd)
            val minRightBound = rightBoundaryTable.query(idxStart, idxEnd)

            if (maxLeftBound <= colStart && minRightBound >= colEnd) {
                val area = (rowEnd - rowStart + 1L) * (colEnd - colStart + 1L)
                if (area > bestArea) bestArea = area
            }
        }
    }

    return bestArea
}

// Sparse table for range min/max. query(l, r) returns the min/max of values[l..r] using the provided combine op.
// Why levels help: naive range min/max is O(length). By precomputing block answers for lengths 1, 2, 4, 8, ...
// any query range can be answered from two blocks in O(1) time instead of scanning the slice.
private class SparseTable(
    values: LongArray,
    private val combine: (Long, Long) -> Long,
) {
    private val table: Array<LongArray> = buildTable(values, combine)

    fun query(l: Int, r: Int): Long {
        if (l == r) return table[0][l]
        val len = r - l + 1
        val k = 31 - Integer.numberOfLeadingZeros(len)
        val span = 1 shl k
        return combine(table[k][l], table[k][r - span + 1])
    }

    companion object {
        private fun buildTable(values: LongArray, combine: (Long, Long) -> Long): Array<LongArray> {
            val n = values.size
            if (n == 0) return emptyArray()
            val maxLog = 32 - Integer.numberOfLeadingZeros(n)
            val table = Array(maxLog) { LongArray(n) }
            table[0] = values.copyOf()

            var level = 1
            while ((1 shl level) <= n) {
                val span = 1 shl level
                val half = span shr 1
                val prev = table[level - 1]
                val current = table[level]
                var idx = 0
                while (idx + span <= n) {
                    current[idx] = combine(prev[idx], prev[idx + half])
                    idx++
                }
                level++
            }
            return table
        }
    }
}

class RowLimits(
    val minRow: Long,
    val maxRow: Long,
    val leftBound: LongArray,
    val rightBound: LongArray,
)

// Sweep vertical edges of the loop to know where the green boundary starts and ends per row.
fun rowLimitSweep(redTiles: List<Coordinate>): RowLimits {
    val addEvents = mutableMapOf<Long, MutableList<Long>>()
    val removeEvents = mutableMapOf<Long, MutableList<Long>>()
    val active = TreeMap<Long, Int>() // multiset of active columns

    val minRow = redTiles.minOf { it.row }
    val maxRow = redTiles.maxOf { it.row }
    val rowCount = (maxRow - minRow + 1).toInt()

    val leftBound = LongArray(rowCount) { Long.MAX_VALUE / 4 }
    val rightBound = LongArray(rowCount) { Long.MIN_VALUE / 4 }

    redTiles
        .plus(redTiles.first())
        .windowed(size = 2)
        .forEach { (first, second) ->
            if (first.column == second.column) { // vertical edge
                val col = first.column
                val low = min(first.row, second.row)
                val high = max(first.row, second.row)
                addEvents.push(low, col)           // column enters the active set at the top of the edge
                removeEvents.push(high + 1, col) // and leaves just after the bottom
            }
        }

    for (row in minRow..maxRow) {
        addEvents[row]?.forEach {
            active[it] = (active[it] ?: 0) + 1
        }
        removeEvents[row]?.forEach {
            val current = (active[it] ?: 0) - 1
            if (current <= 0) {
                active.remove(it)
            } else {
                active[it] = current
            }
        }

        if (active.isNotEmpty()) {
            val index = (row - minRow).toInt()
            leftBound[index] = active.firstKey()
            rightBound[index] = active.lastKey()
        }
    }

    return RowLimits(minRow, maxRow, leftBound, rightBound)
}

fun <T> List<T>.combinations(): List<Pair<T, T>> {
    return flatMapIndexed { i, a ->
        drop(i + 1).map { b -> a to b }
    }
}

fun <S, T> MutableMap<S, MutableList<T>>.push(key: S, value: T) {
    computeIfAbsent(key) { mutableListOf() }.add(value)
}
