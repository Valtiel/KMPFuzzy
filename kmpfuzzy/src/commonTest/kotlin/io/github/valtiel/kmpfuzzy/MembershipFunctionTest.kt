package io.github.valtiel.kmpfuzzy

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MembershipFunctionTest {
    private val eps = 1e-9

    @Test
    fun triangularPeakAndEdges() {
        val tri = TriangularMembershipFunction(0.0, 5.0, 10.0)
        assertEquals(0.0, tri.membershipOf(0.0), eps)
        assertEquals(0.5, tri.membershipOf(2.5), eps)
        assertEquals(1.0, tri.membershipOf(5.0), eps)
        assertEquals(0.5, tri.membershipOf(7.5), eps)
        assertEquals(0.0, tri.membershipOf(10.0), eps)
        assertEquals(0.0, tri.membershipOf(20.0), eps)
    }

    @Test
    fun trapezoidalPlateauAndInfiniteShoulder() {
        val trap = TrapezoidalMembershipFunction(0.0, 2.0, 4.0, 6.0)
        assertEquals(0.0, trap.membershipOf(0.0), eps)
        assertEquals(0.5, trap.membershipOf(1.0), eps)
        assertEquals(1.0, trap.membershipOf(3.0), eps)
        assertEquals(0.5, trap.membershipOf(5.0), eps)
        assertEquals(0.0, trap.membershipOf(6.0), eps)

        val shoulder = TrapezoidalMembershipFunction(
            80.0, 90.0, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY,
        )
        assertEquals(0.0, shoulder.membershipOf(80.0), eps)
        assertEquals(0.5, shoulder.membershipOf(85.0), eps)
        assertEquals(1.0, shoulder.membershipOf(1_000.0), eps)
        assertTrue(!shoulder.support.isFinite)
    }

    @Test
    fun gaussianIsSymmetricAndPeaksAtMean() {
        val g = GaussianMembershipFunction(0.0, 1.0)
        assertEquals(1.0, g.membershipOf(0.0), eps)
        assertEquals(g.membershipOf(-1.0), g.membershipOf(1.0), eps)
        assertTrue(g.membershipOf(1.0) in 0.0..1.0)
    }

    @Test
    fun rectangularIsCrisp() {
        val r = RectangularMembershipFunction(2.0, 4.0)
        assertEquals(1.0, r.membershipOf(2.0), eps)
        assertEquals(1.0, r.membershipOf(3.0), eps)
        assertEquals(1.0, r.membershipOf(4.0), eps)
        assertEquals(0.0, r.membershipOf(4.0001), eps)
    }

    @Test
    fun invalidParametersThrow() {
        assertFailsWith<InvalidMembershipFunctionError> { TriangularMembershipFunction(10.0, 5.0, 0.0) }
        assertFailsWith<InvalidMembershipFunctionError> { GaussianMembershipFunction(0.0, 0.0) }
        assertFailsWith<InvalidMembershipFunctionError> { TrapezoidalMembershipFunction(4.0, 3.0, 2.0, 1.0) }
    }

    @Test
    fun intervalUnionSpansExtremes() {
        val union = Interval.union(listOf(Interval(0.0, 20.0), Interval(60.0, 100.0)))
        assertEquals(0.0, union.lower, eps)
        assertEquals(100.0, union.upper, eps)
        assertTrue(union.isFinite)
    }
}
