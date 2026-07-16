package io.github.valtiel.kmpfuzzy

/**
 * A named fuzzy set belonging to a [LinguisticVariable]. Implements [FuzzyTerm] so it can be
 * used directly inside a rule antecedent (e.g. `cold and dry`).
 */
class FuzzySet internal constructor(
    val label: String,
    val variableLabel: String,
    val membershipFunction: MembershipFunction,
) : FuzzyTerm {
    override fun evaluate(inputs: Map<String, Double>): Double {
        val value = inputs[variableLabel] ?: throw UnknownVariableError(variableLabel)
        return membershipFunction.membershipOf(value)
    }

    fun very(): FuzzyTerm = Hedge(this, 2.0)
    fun fairly(): FuzzyTerm = Hedge(this, 0.5)
    fun complement(): FuzzyTerm = FuzzyNot(this)
}

/**
 * A linguistic variable such as `TEMPERATURE`, holding one or more named fuzzy sets.
 *
 * [universe] can be supplied explicitly (recommended for output variables) or left null to be
 * inferred from the finite support of the variable's sets.
 */
class LinguisticVariable(
    val label: String,
    val universe: Interval? = null,
) {
    private val sets = LinkedHashMap<String, FuzzySet>()

    val fuzzySets: List<FuzzySet> get() = sets.values.toList()

    fun addSet(label: String, membershipFunction: MembershipFunction): FuzzySet {
        if (sets.containsKey(label)) throw DuplicateSetLabelError(label)
        val set = FuzzySet(label, this.label, membershipFunction)
        sets[label] = set
        return set
    }

    fun set(label: String): FuzzySet =
        sets[label] ?: throw InvalidMembershipFunctionError("Unknown fuzzy set '$label' on variable '${this.label}'")

    /** The interval over which this variable is sampled during defuzzification. */
    fun resolveUniverse(): Interval {
        universe?.let { return it }
        if (sets.isEmpty()) {
            throw InvalidUniverseError("Variable '$label' has no sets and no explicit universe")
        }
        val finite = sets.values.map { it.membershipFunction.support }.filter { it.isFinite }
        if (finite.isEmpty()) {
            throw InvalidUniverseError("Cannot infer a finite universe for variable '$label'; provide one explicitly")
        }
        return Interval.union(finite)
    }
}
