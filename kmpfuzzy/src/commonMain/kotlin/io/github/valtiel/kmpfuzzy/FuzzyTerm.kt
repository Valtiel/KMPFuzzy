package io.github.valtiel.kmpfuzzy

import kotlin.math.pow

/**
 * A node in a rule antecedent that yields a truth value in [0, 1] for a set of crisp inputs.
 */
interface FuzzyTerm {
    fun evaluate(inputs: Map<String, Double>): Double
}

/** Conjunction — the minimum of its terms (classic Mamdani AND). */
class FuzzyAnd(val terms: List<FuzzyTerm>) : FuzzyTerm {
    init { require(terms.isNotEmpty()) { "FuzzyAnd requires at least one term" } }
    override fun evaluate(inputs: Map<String, Double>): Double = terms.minOf { it.evaluate(inputs) }
}

/** Disjunction — the maximum of its terms (classic Mamdani OR). */
class FuzzyOr(val terms: List<FuzzyTerm>) : FuzzyTerm {
    init { require(terms.isNotEmpty()) { "FuzzyOr requires at least one term" } }
    override fun evaluate(inputs: Map<String, Double>): Double = terms.maxOf { it.evaluate(inputs) }
}

/** Complement — 1 minus the term's truth value. */
class FuzzyNot(val term: FuzzyTerm) : FuzzyTerm {
    override fun evaluate(inputs: Map<String, Double>): Double = 1.0 - term.evaluate(inputs)
}

/** Linguistic hedge — raises the term's truth value to [power] (very = 2.0, fairly = 0.5). */
class Hedge(val term: FuzzyTerm, val power: Double) : FuzzyTerm {
    override fun evaluate(inputs: Map<String, Double>): Double = term.evaluate(inputs).pow(power)
}

// --- Idiomatic Kotlin builders --------------------------------------------------------------

infix fun FuzzyTerm.and(other: FuzzyTerm): FuzzyTerm = FuzzyAnd(listOf(this, other))
infix fun FuzzyTerm.or(other: FuzzyTerm): FuzzyTerm = FuzzyOr(listOf(this, other))
fun FuzzyTerm.complement(): FuzzyTerm = FuzzyNot(this)
fun FuzzyTerm.very(): FuzzyTerm = Hedge(this, 2.0)
fun FuzzyTerm.fairly(): FuzzyTerm = Hedge(this, 0.5)

// --- SwiftyFuzzy-style operators ------------------------------------------------------------

/** Mirrors SwiftyFuzzy's `FuzzyOp.and(...)` / `.or(...)` / `.not(...)`. */
object FuzzyOp {
    fun and(vararg terms: FuzzyTerm): FuzzyTerm = FuzzyAnd(terms.toList())
    fun or(vararg terms: FuzzyTerm): FuzzyTerm = FuzzyOr(terms.toList())
    fun not(term: FuzzyTerm): FuzzyTerm = FuzzyNot(term)
}
