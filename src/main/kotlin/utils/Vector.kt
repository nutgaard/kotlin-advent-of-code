package utils

import kotlin.math.sqrt

data class Vector(
    val x: Long,
    val y: Long,
) {
    fun length() = sqrt(((x * x) + (y * y)).toDouble())

    fun negate() = Vector(-x, -y)

    companion object {
        operator fun invoke(x: Int, y: Int) = Vector(x.toLong(), y.toLong())
    }

    operator fun plus(other: Vector): Vector {
        return Vector(x = this.x + other.x, y = this.y + other.y)
    }
}