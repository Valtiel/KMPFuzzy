package io.github.valtiel.kmpfuzzy

import kotlin.math.max
import kotlin.math.min

/** Whether a variable feeds inputs into the controller or receives a defuzzified output. */
enum class VariableRole { INPUT, OUTPUT }

/** Diagnostics captured for the most recent [BasicFuzzyController.evaluate] call. */
data class EvaluationTrace(
    val inputs: Map<String, Double>,
    val firingStrengths: List<Double>,
    val outputs: Map<String, Double>,
)

/**
 * A Mamdani-style fuzzy inference controller.
 *
 * Add input/output [LinguisticVariable]s, add [Rule]s, pick a [Defuzzifier], then call
 * [evaluate] with a map of crisp inputs to obtain a map of crisp outputs.
 */
class BasicFuzzyController {
    private data class Entry(val variable: LinguisticVariable, val role: VariableRole)

    private val variables = LinkedHashMap<String, Entry>()
    private val rules = mutableListOf<Rule>()
    private var defuzzifier: Defuzzifier = CentroidMethod()

    var lastEvaluation: EvaluationTrace? = null
        private set

    fun addVariable(variable: LinguisticVariable, role: VariableRole) {
        variables[variable.label] = Entry(variable, role)
    }

    val inputVariables: List<LinguisticVariable>
        get() = variables.values.filter { it.role == VariableRole.INPUT }.map { it.variable }

    val outputVariables: List<LinguisticVariable>
        get() = variables.values.filter { it.role == VariableRole.OUTPUT }.map { it.variable }

    fun addRule(antecedent: FuzzyTerm, consequent: FuzzySet, weight: Double = 1.0) {
        rules.add(Rule(antecedent, consequent, weight))
    }

    fun setDefuzzifier(defuzzifier: Defuzzifier) {
        this.defuzzifier = defuzzifier
    }

    /** Degree of membership of every set of every known variable for [inputs], keyed `VARIABLE.set`. */
    fun currentDegreesOfMembership(inputs: Map<String, Double>): Map<String, Double> {
        val result = LinkedHashMap<String, Double>()
        for (entry in variables.values) {
            val value = inputs[entry.variable.label] ?: continue
            for (set in entry.variable.fuzzySets) {
                result["${entry.variable.label}.${set.label}"] = set.membershipFunction.membershipOf(value)
            }
        }
        return result
    }

    /** Firing strength of each rule, in insertion order, for [inputs]. */
    fun effectiveFiringStrength(inputs: Map<String, Double>): List<Double> =
        rules.map { it.firingStrength(inputs) }

    /**
     * Runs Mamdani inference: fuzzify [inputs], fire rules, aggregate each output variable's
     * clipped consequents (max of mins) and defuzzify.
     *
     * @param outputLabels optionally restrict which output variables are computed.
     */
    fun evaluate(inputs: Map<String, Double>, outputLabels: Set<String>? = null): Map<String, Double> {
        val firing = rules.map { it.firingStrength(inputs) }
        val targets = outputVariables.filter { outputLabels == null || it.label in outputLabels }

        val outputs = LinkedHashMap<String, Double>()
        for (variable in targets) {
            val relevant = rules.mapIndexedNotNull { index, rule ->
                if (rule.consequent.variableLabel == variable.label) index to rule else null
            }
            if (relevant.isEmpty()) continue

            val universe = variable.resolveUniverse()
            val aggregated: (Double) -> Double = { x ->
                var agg = 0.0
                for ((index, rule) in relevant) {
                    val clipped = min(firing[index], rule.consequent.membershipFunction.membershipOf(x))
                    agg = max(agg, clipped)
                }
                agg
            }
            outputs[variable.label] = defuzzifier.defuzzify(aggregated, universe)
        }

        lastEvaluation = EvaluationTrace(inputs, firing, outputs)
        return outputs
    }
}
