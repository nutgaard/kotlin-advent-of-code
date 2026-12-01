package year2025.day08

import utils.*
import kotlin.math.pow
import kotlin.math.sqrt

const val dir = "year2025/day08"
fun main() {
    val testInputPart1 = readInput("${dir}/Part01_test")
    val testInputPart2 = readInput("${dir}/Part02_test")

    verifySolution(testInputPart1, 40, bind(10, ::part1))
    verifySolution(testInputPart2, 25272, ::part2)

    val input = readInput("$dir/Input")

    timed("part1") { part1(1000, input).println() }
    timed("part2") { part2(input).println() }
}

fun part1(connectionToMake: Int, input: List<String>): Long {
    val boxes = input.map { line ->
        val (x, y, z) = line.split(",").map { it.toInt() }
        Coordinate3D(x, y, z)
    }
    val connections = mutableMapOf<Coordinate3D, MutableList<Coordinate3D>>()
    var boxPairs = boxes.combinations()
        .map { it + it.first.distanceTo(it.second) }
        .sortedBy { it.third }

    repeat(connectionToMake) {
        val shortest = boxPairs.first()
        boxPairs = boxPairs.drop(1)

        if (!alreadyConnected(shortest.first, shortest.second, connections)) {
            connections.addToList(shortest.first, shortest.second)
            connections.addToList(shortest.second, shortest.first)
        }
    }

    val circuits = findCircuits(connections)
    return circuits
        .map { it.size }
        .sortedDescending()
        .take(3)
        .fold(1L) { acc, ds -> acc * ds }
}

fun part2(input: List<String>): Int {
    val boxes = input.map { line ->
        val (x, y, z) = line.split(",").map { it.toInt() }
        Coordinate3D(x, y, z)
    }
    val connections = mutableMapOf<Coordinate3D, MutableList<Coordinate3D>>()
    var boxPairs = boxes.combinations()
        .map { it + it.first.distanceTo(it.second) }
        .sortedBy { it.third }

    val startingPoint = boxes.first()

    while (true) {
        val shortest = boxPairs.first()
        boxPairs = boxPairs.drop(1)

        if (!alreadyConnected(shortest.first, shortest.second, connections)) {
            connections.addToList(shortest.first, shortest.second)
            connections.addToList(shortest.second, shortest.first)
        }
        val circuit = findCircuit(startingPoint, connections, mutableListOf())
        if (circuit.size == boxes.size) {
            // Found one network
            return shortest.first.x * shortest.second.x
        }
    }
}

fun <S, T> MutableMap<S, MutableList<T>>.addToList(key: S, value: T) {
    val list = this[key] ?: mutableListOf()
    list.add(value)
    this[key] = list
}

fun findCircuits(connections: Map<Coordinate3D, List<Coordinate3D>>): List<List<Coordinate3D>> {
    val visited = mutableListOf<Coordinate3D>()
    val circuits = mutableListOf<List<Coordinate3D>>()
    for (startingPoint in connections.keys) {
        if (startingPoint in visited) continue
        circuits.add(findCircuit(startingPoint, connections, visited))
    }
    return circuits
}

fun findCircuit(
    startingPoint: Coordinate3D,
    connections: Map<Coordinate3D, List<Coordinate3D>>,
    visited: MutableList<Coordinate3D>
): List<Coordinate3D> {
    val circuit = mutableListOf<Coordinate3D>()
    val stack = ConfigurableDeque.Stack<Coordinate3D>()
    stack.add(startingPoint)

    while (stack.isNotEmpty()) {
        val element = stack.pop()
        if (element in visited) continue
        visited.add(element)
        circuit.add(element)

        val children = connections[element] ?: emptyList()
        stack.addAll(children)
    }

    return circuit
}

fun alreadyConnected(
    first: Coordinate3D,
    second: Coordinate3D,
    connections: Map<Coordinate3D, List<Coordinate3D>>
): Boolean {
    if (first == second) return true

    val listOfNodes = connections.keys
    val visited = mutableListOf<Coordinate3D>()
    if (!(listOfNodes.contains(first) && listOfNodes.contains(second))) {
        return false
    }

    val stack = ConfigurableDeque.Stack<Coordinate3D>()
    stack.add(first)

    while (stack.isNotEmpty()) {
        val element = stack.pop()

        if (element in visited) continue
        visited.add(element)

        if (element == second) return true

        val elementConncetions = connections[element] ?: emptyList()
        stack.addAll(elementConncetions)
    }
    return false
}

data class Coordinate3D(val x: Int, val y: Int, val z: Int) {
    fun distanceTo(other: Coordinate3D): Double {
        return sqrt(
            (this.x - other.x).toDouble().pow(2) +
                    (this.y - other.y).toDouble().pow(2) +
                    (this.z - other.z).toDouble().pow(2)
        )
    }
}

fun <T, D : Iterable<T>> D.cartesianProduct(other: D): List<Pair<T, T>> {
    return buildList {
        for (v1 in this@cartesianProduct) {
            for (v2 in other) {
                add(v1 to v2)
            }
        }
    }
}

fun <T> List<T>.combinations(): List<Pair<T, T>> {
    return flatMapIndexed { i, a ->
        drop(i + 1).map { b -> a to b }
    }
}


operator fun <S, T, V> Pair<S, T>.plus(value: V): Triple<S, T, V> {
    return Triple(this.first, this.second, value)
}