package year2025.day10

import utils.SizeAwareBitSet
import utils.println
import utils.readInput
import utils.timed
import utils.verifySolution

const val dir = "year2025/day10"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 7, ::part1)
    verifySolution(testInputPart2, -1, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(input: List<String>): Int {
    val schematics = input.map(::parse)
    return schematics.sumOf { minPresses(it) }
}

fun part2(input: List<String>): Int {
    return -1
}

data class Schematic(
    val target: SizeAwareBitSet,
    val buttons: List<SizeAwareBitSet>,
    val joltages: List<Int>,
)
fun parse(input: String): Schematic {
    val parts = input.split(' ')

    val targetStr = parts.first().stripWrapper()
    val target = SizeAwareBitSet(targetStr.length)
    targetStr.forEachIndexed { idx, it ->
        if (it == '#') {
            target.set(idx)
        } else {
            target.clear(idx)
        }
    }

    val buttonStr = parts.drop(1).dropLast(1)
    val buttons = buttonStr.map { btn ->
        val mask = SizeAwareBitSet(target.size())
        btn.stripWrapper().split(',')
            .map { it.toInt() }
            .forEach {
                mask.set(it)
            }
        mask
    }
    return Schematic(
        target = target,
        buttons = buttons,
        joltages = parts.last().stripWrapper().split(',').map { it.toInt() }
    )
}

fun String.stripWrapper(): String = this.drop(1).dropLast(1)

private data class BasisRow(
    val vector: SizeAwareBitSet, // toggles produced by this combination
    val coeff: SizeAwareBitSet,  // which buttons make up this vector
    val pivot: Int,
)

private fun SizeAwareBitSet.copy(): SizeAwareBitSet = SizeAwareBitSet(nbits).also { it.or(this) }

private fun minPresses(schematic: Schematic): Int {
    val buttonCount = schematic.buttons.size

    // Build reduced row-echelon form basis of button vectors and track which buttons combine to make each row.
    val basis = mutableListOf<BasisRow>()
    for (idx in schematic.buttons.indices) {
        val vec = schematic.buttons[idx].copy()
        val coeff = SizeAwareBitSet(buttonCount).also { it.set(idx) }
        insertIntoBasis(vec, coeff, basis)
    }

    // Solve for one particular solution that reaches the target.
    val targetVec = schematic.target.copy()
    val particular = SizeAwareBitSet(buttonCount)
    for (row in basis) {
        if (targetVec[row.pivot]) {
            targetVec.xor(row.vector)
            particular.xor(row.coeff)
        }
    }
    if (!targetVec.isEmpty) return Int.MAX_VALUE // no solution

    // Build nullspace basis (one vector per free variable).
    val pivotColumns = basis.map { it.pivot }.toSet()
    val nullspace = mutableListOf<SizeAwareBitSet>()
    for (btn in 0 until buttonCount) {
        if (btn in pivotColumns) continue
        val vec = schematic.buttons[btn].copy()
        val coeff = SizeAwareBitSet(buttonCount).also { it.set(btn) }
        for (row in basis) {
            if (vec[row.pivot]) {
                vec.xor(row.vector)
                coeff.xor(row.coeff)
            }
        }
        nullspace.add(coeff)
    }

    // Enumerate combinations of nullspace vectors to find minimal press count.
    val freeCount = nullspace.size
    var best = particular.cardinality()
    if (freeCount == 0) return best
    if (freeCount <= 22) {
        val limit = 1 shl freeCount
        for (mask in 0 until limit) {
            var candidate = particular.copy()
            var m = mask
            var idx = 0
            while (m != 0) {
                if ((m and 1) == 1) candidate.xor(nullspace[idx])
                idx++
                m = m shr 1
            }
            val presses = candidate.cardinality()
            if (presses < best) best = presses
        }
    } else {
        // Meet-in-the-middle for larger nullspaces.
        val mid = freeCount / 2
        val left = nullspace.subList(0, mid)
        val right = nullspace.subList(mid, freeCount)

        val leftCombos = mutableListOf<Pair<SizeAwareBitSet, Int>>()
        val leftLimit = 1 shl left.size
        for (mask in 0 until leftLimit) {
            var acc = SizeAwareBitSet(buttonCount)
            var m = mask
            var idx = 0
            while (m != 0) {
                if ((m and 1) == 1) acc.xor(left[idx])
                idx++
                m = m shr 1
            }
            leftCombos.add(acc to acc.cardinality())
        }

        val rightLimit = 1 shl right.size
        val rightCombos = ArrayList<Pair<SizeAwareBitSet, Int>>(rightLimit)
        for (mask in 0 until rightLimit) {
            var acc = SizeAwareBitSet(buttonCount)
            var m = mask
            var idx = 0
            while (m != 0) {
                if ((m and 1) == 1) acc.xor(right[idx])
                idx++
                m = m shr 1
            }
            rightCombos.add(acc to acc.cardinality())
        }

        // Simple cross-join; input sizes are small, so this is fine.
        for ((lVec, _) in leftCombos) {
            for ((rVec, _) in rightCombos) {
                val candidate = particular.copy().apply {
                    xor(lVec)
                    xor(rVec)
                }
                val presses = candidate.cardinality()
                if (presses < best) best = presses
            }
        }
    }

    return best
}

private fun insertIntoBasis(vec: SizeAwareBitSet, coeff: SizeAwareBitSet, basis: MutableList<BasisRow>) {
    var vector = vec
    var coefficients = coeff

    // Eliminate against existing rows.
    for (row in basis) {
        if (vector[row.pivot]) {
            vector = vector.copy().also { it.xor(row.vector) }
            coefficients = coefficients.copy().also { it.xor(row.coeff) }
        }
    }

    if (vector.isEmpty) return // dependent
    val pivot = vector.nextSetBit(0)
    val newRow = BasisRow(vector, coefficients, pivot)

    // Make the new pivot the only set bit in its column.
    for (row in basis) {
        if (row.vector[pivot]) {
            row.vector.xor(vector)
            row.coeff.xor(coefficients)
        }
    }

    basis.add(newRow)
}
