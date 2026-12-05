package io.github.ice909.microgesture

import kotlin.math.abs

data class Twist(val direction: Int, val count: Int)

class Detector {
    private var leading = 0
    private var peakAt = 0L
    private var completedAt = 0L
    private var pending = 0
    private val window = 297L

    fun sample(now: Long, x: Float, y: Float, z: Float, thresholds: FloatArray,
               doubleEnabled: BooleanArray): Twist? {
        val signedAxis = when {
            abs(x) > thresholds[0] && x*x > 1.1 * (y*y + z*z) -> if (x > 0) 1 else -1
            abs(y) > thresholds[1] && abs(y) > 1.5 * (abs(x) + abs(z)) -> if (y > 0) 2 else -2
            abs(z) > thresholds[2] && z*z > 1.1 * (x*x + y*y) -> if (z > 0) 3 else -3
            else -> 0
        }
        if (signedAxis != 0) {
            if (signedAxis == -leading && now - peakAt < window) {
                peakAt = 0
                completedAt = now
                if (pending == leading) {
                    pending = 0
                    return Twist(leading, 2)
                }
                if (doubleEnabled[abs(leading)-1]) pending = leading
                else return Twist(leading, 1)
            } else if (signedAxis == leading || now - maxOf(peakAt, completedAt) > window) {
                leading = signedAxis
                peakAt = now
            }
        }
        if (pending != 0 && now - completedAt > window) {
            val result = Twist(pending, 1)
            pending = 0
            return result
        }
        return null
    }
}
