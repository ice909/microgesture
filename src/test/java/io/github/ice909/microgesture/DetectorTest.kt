package io.github.ice909.microgesture

import org.junit.Assert.*
import org.junit.Test

class DetectorTest {
    private val threshold = FloatArray(3) { (0.9 + 10 / 30.0 * 5).toFloat() }
    private val doubles = BooleanArray(3)
    private val detector = Detector()
    private fun input(t: Long, x: Float = 0f, y: Float = 0f, z: Float = 0f) =
        detector.sample(10000L + t, x, y, z, threshold, doubles)

    @Test fun detectsBothSignsOnEveryAxis() {
        for (axis in 0..2) for (sign in listOf(-1, 1)) {
            val fresh = Detector()
            val v = FloatArray(3)
            v[axis] = sign * 4f
            assertNull(fresh.sample(10000, v[0], v[1], v[2], threshold, doubles))
            assertEquals(Twist(sign*(axis+1),1), fresh.sample(10296, -v[0], -v[1], -v[2], threshold, doubles))
        }
    }
    @Test fun rejectsReversalExactlyAtWindow() {
        input(0,4f)
        assertNull(input(297,-4f))
    }
    @Test fun rejectsAmbiguousDiagonalAndThresholdEquality() {
        input(0,4f,4f)
        assertNull(input(30,-4f,-4f))
        input(400,threshold[0])
        assertNull(input(440,-4f))
    }
    @Test fun pendingSingleWaitsUntilAfterWindow() {
        doubles[0] = true
        input(0,4f)
        assertNull(input(30,-4f))
        assertNull(input(327))
        assertEquals(Twist(1,1), input(328))
    }
    @Test fun sameDirectionPairBecomesDouble() {
        doubles[1] = true
        input(0,y=-4f)
        input(30,y=4f)
        input(100,y=-4f)
        assertEquals(Twist(-2,2), input(140,y=4f))
        assertNull(input(500))
    }
}
