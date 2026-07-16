package io.github.valtiel.kmpfuzzy

/** Base type for all errors raised by KMPFuzzy. */
sealed class FuzzyException(message: String) : RuntimeException(message)

/** Thrown when two fuzzy sets with the same label are added to a variable. */
class DuplicateSetLabelError(label: String) :
    FuzzyException("A fuzzy set labelled '$label' already exists on this variable")

/** Thrown when a membership function is constructed with invalid parameters. */
class InvalidMembershipFunctionError(reason: String) : FuzzyException(reason)

/** Thrown when a rule references a variable that has no value in the provided inputs. */
class UnknownVariableError(label: String) :
    FuzzyException("No input value found for variable '$label'")

/** Thrown when an output variable's universe of discourse cannot be resolved to a finite interval. */
class InvalidUniverseError(reason: String) : FuzzyException(reason)
