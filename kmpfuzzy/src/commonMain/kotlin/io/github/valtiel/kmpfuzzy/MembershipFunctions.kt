package io.github.valtiel.kmpfuzzy

import kotlin.math.exp

/**
 * A closed interval on the real line. Endpoints may be infinite.
 */
data class Interval(val lower: Double, val upper: Double) {
    init {
        require(lower <= upper) { "Interval lower ($lower) must be <= upper ($upper)" }
    }

    val isFinite: Boolean get() = lower.isFinite() && upper.isFinite()
    val midpoint: Double get() = (lower + upper) / 2.0

    companion object {
        fun union(intervals: List<Interval>): Interval {
            require(intervals.isNotEmpty()) { "Cannot compute the union of an empty list of intervals" }
            return Interval(intervals.minOf { it.lower }, intervals.maxOf { it.upper })
        }
    }
}

/**
 * Maps a crisp value to a membership degree in the range [0, 1].
 */
interface MembershipFunction {
    fun membershipOf(value: Double): Double

    /** The support used for defuzzification sampling / universe inference. May be infinite. */
    val support: Interval
}

/**
 * Triangular membership function with corners a <= b <= c (peak at b).
 */
class TriangularMembershipFunction(
    val a: Double,
    val b: Double,
    val c: Double,
) : MembershipFunction {
    init {
        if (!(a <= b && b <= c)) {
            throw InvalidMembershipFunctionError("Triangular requires a <= b <= c (got a=$a, b=$b, c=$c)")
        }
    }

    override fun membershipOf(value: Double): Double = when {
        value <= a || value >= c -> 0.0
        value == b -> 1.0
        value < b -> (value - a) / (b - a)
        else -> (c - value) / (c - b)
    }

    override val support: Interval get() = Interval(a, c)
}

/**
 * Trapezoidal membership function with corners a <= b <= c <= d.
 * Use a == b for a left shoulder and c == d == +Infinity for a right shoulder.
 */
class TrapezoidalMembershipFunction(
    val a: Double,
    val b: Double,
    val c: Double,
    val d: Double,
) : MembershipFunction {
    init {
        if (!(a <= b && b <= c && c <= d)) {
            throw InvalidMembershipFunctionError("Trapezoidal requires a <= b <= c <= d (got a=$a, b=$b, c=$c, d=$d)")
        }
        if (a == Double.NEGATIVE_INFINITY) {
            throw InvalidMembershipFunctionError("Trapezoidal 'a' must be finite; use a == b for a left shoulder")
        }
        if (d == Double.POSITIVE_INFINITY && c != Double.POSITIVE_INFINITY) {
            throw InvalidMembershipFunctionError("Trapezoidal with infinite 'd' must also have infinite 'c' (right shoulder)")
        }
    }

    override fun membershipOf(value: Double): Double = when {
        value <= a -> 0.0
        value < b -> (value - a) / (b - a)
        value <= c -> 1.0
        value < d -> (d - value) / (d - c)
        else -> 0.0
    }

    override val support: Interval get() = Interval(a, d)
}

/**
 * Rectangular (crisp) membership function: 1 on [a, b], 0 elsewhere.
 */
class RectangularMembershipFunction(
    val a: Double,
    val b: Double,
) : MembershipFunction {
    init {
        if (a > b) throw InvalidMembershipFunctionError("Rectangular requires a <= b (got a=$a, b=$b)")
    }

    override fun membershipOf(value: Double): Double = if (value in a..b) 1.0 else 0.0

    override val support: Interval get() = Interval(a, b)
}

/**
 * Gaussian membership function centred at [mean] with standard deviation [sigma] (> 0).
 */
class GaussianMembershipFunction(
    val mean: Double,
    val sigma: Double,
) : MembershipFunction {
    init {
        if (sigma <= 0.0) throw InvalidMembershipFunctionError("Gaussian requires sigma > 0 (got $sigma)")
    }

    override fun membershipOf(value: Double): Double {
        val z = (value - mean) / sigma
        return exp(-0.5 * z * z)
    }

    /** ~4 sigma covers > 99.99% of the curve — a safe finite support for sampling. */
    override val support: Interval get() = Interval(mean - 4.0 * sigma, mean + 4.0 * sigma)
}
