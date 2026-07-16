package io.github.valtiel.kmpfuzzy

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FuzzyControllerTest {

    @Test
    fun hotAndHumidYieldsHighFanSpeed() {
        val speed = FuzzyDemos.thermostat(temperature = 90.0, humidity = 90.0)
        assertTrue(speed > 70.0, "Expected a high fan speed, got $speed")
    }

    @Test
    fun coldAndDryYieldsLowFanSpeed() {
        val speed = FuzzyDemos.thermostat(temperature = 40.0, humidity = 10.0)
        assertTrue(speed < 30.0, "Expected a low fan speed, got $speed")
    }

    @Test
    fun comfortableYieldsMediumFanSpeed() {
        val speed = FuzzyDemos.thermostat(temperature = 72.0, humidity = 40.0)
        assertTrue(speed in 30.0..70.0, "Expected a medium fan speed, got $speed")
    }

    @Test
    fun washingMachineHeavyLargeRunsLong() {
        val heavyBigLoad = FuzzyDemos.washingMachine(load = 9.0, dirt = 95.0)
        val lightSmallLoad = FuzzyDemos.washingMachine(load = 1.0, dirt = 5.0)
        assertTrue(heavyBigLoad > lightSmallLoad, "Heavy/large load should wash longer than light/small")
        assertTrue(heavyBigLoad > 80.0, "Expected a long wash, got $heavyBigLoad")
        assertTrue(lightSmallLoad < 40.0, "Expected a short wash, got $lightSmallLoad")
    }

    @Test
    fun infixAndFuzzyOpProduceSameResult() {
        val v = LinguisticVariable("T")
        val a = v.addSet("a", TriangularMembershipFunction(0.0, 5.0, 10.0))
        val b = v.addSet("b", TriangularMembershipFunction(2.0, 7.0, 12.0))
        val inputs = mapOf("T" to 6.0)
        assertEquals((a and b).evaluate(inputs), FuzzyOp.and(a, b).evaluate(inputs), 1e-12)
        assertEquals((a or b).evaluate(inputs), FuzzyOp.or(a, b).evaluate(inputs), 1e-12)
    }

    @Test
    fun hedgesModifyTruthValue() {
        val v = LinguisticVariable("T")
        val warm = v.addSet("warm", TriangularMembershipFunction(0.0, 10.0, 20.0))
        val inputs = mapOf("T" to 5.0) // membership 0.5
        assertEquals(0.5, warm.evaluate(inputs), 1e-9)
        assertEquals(0.25, warm.very().evaluate(inputs), 1e-9)
        assertTrue(warm.fairly().evaluate(inputs) > 0.5)
        assertEquals(0.5, warm.complement().evaluate(inputs), 1e-9)
    }

    @Test
    fun degreesOfMembershipAreExposed() {
        val controller = BasicFuzzyController()
        val t = LinguisticVariable("T")
        t.addSet("cold", TrapezoidalMembershipFunction(0.0, 0.0, 60.0, 68.0))
        controller.addVariable(t, VariableRole.INPUT)
        val degrees = controller.currentDegreesOfMembership(mapOf("T" to 30.0))
        assertEquals(1.0, degrees.getValue("T.cold"), 1e-9)
    }

    @Test
    fun duplicateSetLabelThrows() {
        val v = LinguisticVariable("X")
        v.addSet("a", TriangularMembershipFunction(0.0, 1.0, 2.0))
        assertFailsWith<DuplicateSetLabelError> {
            v.addSet("a", TriangularMembershipFunction(0.0, 1.0, 2.0))
        }
    }

    @Test
    fun unknownVariableThrows() {
        val v = LinguisticVariable("X")
        val a = v.addSet("a", TriangularMembershipFunction(0.0, 1.0, 2.0))
        assertFailsWith<UnknownVariableError> { a.evaluate(mapOf("Y" to 1.0)) }
    }
}
