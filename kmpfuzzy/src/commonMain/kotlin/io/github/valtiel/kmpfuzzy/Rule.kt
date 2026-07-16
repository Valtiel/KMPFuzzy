package io.github.valtiel.kmpfuzzy

/**
 * A fuzzy rule: IF [antecedent] THEN [consequent], scaled by an optional [weight] in [0, 1].
 */
class Rule(
    val antecedent: FuzzyTerm,
    val consequent: FuzzySet,
    val weight: Double = 1.0,
) {
    init {
        if (weight < 0.0 || weight > 1.0) {
            throw InvalidMembershipFunctionError("Rule weight must be in [0, 1] (got $weight)")
        }
    }

    /** The antecedent's truth value scaled by the rule weight. */
    fun firingStrength(inputs: Map<String, Double>): Double = antecedent.evaluate(inputs) * weight
}
