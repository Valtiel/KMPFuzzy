package io.github.valtiel.kmpfuzzy

import kotlin.math.abs

/**
 * Turns an aggregated membership function, sampled over a variable's [Interval] universe,
 * into a single crisp value.
 */
interface Defuzzifier {
    fun defuzzify(aggregated: (Double) -> Double, universe: Interval): Double
}

internal fun sampleUniverse(universe: Interval, sampleCount: Int): DoubleArray {
    require(sampleCount >= 2) { "sampleCount must be >= 2 (got $sampleCount)" }
    if (!universe.isFinite) {
        throw InvalidUniverseError("Cannot defuzzify over an infinite universe $universe")
    }
    val step = (universe.upper - universe.lower) / (sampleCount - 1)
    return DoubleArray(sampleCount) { universe.lower + it * step }
}

private fun maximaPoints(
    aggregated: (Double) -> Double,
    universe: Interval,
    sampleCount: Int,
): List<Double> {
    val xs = sampleUniverse(universe, sampleCount)
    var max = 0.0
    for (x in xs) {
        val m = aggregated(x)
        if (m > max) max = m
    }
    if (max == 0.0) return emptyList()
    val epsilon = 1e-9
    return xs.filter { abs(aggregated(it) - max) <= epsilon }
}

/** Centre of gravity (COG). The most common defuzzifier. */
class CentroidMethod(val sampleCount: Int = 100) : Defuzzifier {
    override fun defuzzify(aggregated: (Double) -> Double, universe: Interval): Double {
        val xs = sampleUniverse(universe, sampleCount)
        var numerator = 0.0
        var denominator = 0.0
        for (x in xs) {
            val m = aggregated(x)
            numerator += x * m
            denominator += m
        }
        return if (denominator == 0.0) universe.midpoint else numerator / denominator
    }
}

/** Mean of the points that attain the maximum aggregated membership. */
class MeanOfMaximaMethod(val sampleCount: Int = 100) : Defuzzifier {
    override fun defuzzify(aggregated: (Double) -> Double, universe: Interval): Double {
        val maxima = maximaPoints(aggregated, universe, sampleCount)
        return if (maxima.isEmpty()) universe.midpoint else maxima.average()
    }
}

/** Smallest of the points that attain the maximum aggregated membership. */
class SmallestOfMaximaMethod(val sampleCount: Int = 100) : Defuzzifier {
    override fun defuzzify(aggregated: (Double) -> Double, universe: Interval): Double {
        val maxima = maximaPoints(aggregated, universe, sampleCount)
        return maxima.minOrNull() ?: universe.midpoint
    }
}

/** Largest of the points that attain the maximum aggregated membership. */
class LargestOfMaximaMethod(val sampleCount: Int = 100) : Defuzzifier {
    override fun defuzzify(aggregated: (Double) -> Double, universe: Interval): Double {
        val maxima = maximaPoints(aggregated, universe, sampleCount)
        return maxima.maxOrNull() ?: universe.midpoint
    }
}
