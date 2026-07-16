package io.github.valtiel.kmpfuzzy

/**
 * Ready-to-run example controllers, mirroring the SwiftyFuzzy demo. Pure common code, so they
 * run identically on JVM, iOS, and every other Kotlin Multiplatform target.
 */
object FuzzyDemos {

    /**
     * Thermostat: temperature (F) + humidity (%) -> fan speed (%).
     */
    fun thermostat(temperature: Double, humidity: Double): Double {
        val controller = BasicFuzzyController()

        val temp = LinguisticVariable("TEMPERATURE")
        val cold = temp.addSet("cold", TrapezoidalMembershipFunction(0.0, 0.0, 60.0, 68.0))
        val comfortable = temp.addSet("comfortable", GaussianMembershipFunction(72.0, 3.0))
        val hot = temp.addSet(
            "hot",
            TrapezoidalMembershipFunction(78.0, 85.0, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY),
        )
        controller.addVariable(temp, VariableRole.INPUT)

        val humidityVar = LinguisticVariable("HUMIDITY")
        val dry = humidityVar.addSet("dry", TriangularMembershipFunction(0.0, 0.0, 50.0))
        val humid = humidityVar.addSet("humid", TrapezoidalMembershipFunction(50.0, 80.0, 100.0, 100.0))
        controller.addVariable(humidityVar, VariableRole.INPUT)

        val fan = LinguisticVariable("FAN_SPEED", universe = Interval(0.0, 100.0))
        val off = fan.addSet("off", TrapezoidalMembershipFunction(0.0, 0.0, 20.0, 40.0))
        val medium = fan.addSet("medium", TriangularMembershipFunction(30.0, 50.0, 70.0))
        val high = fan.addSet("high", TrapezoidalMembershipFunction(60.0, 80.0, 100.0, 100.0))
        controller.addVariable(fan, VariableRole.OUTPUT)

        // Idiomatic Kotlin infix style; FuzzyOp.and(cold, dry) works too.
        controller.addRule(cold and dry, off)
        controller.addRule(comfortable, medium)
        controller.addRule(hot and humid, high)
        controller.addRule(hot, high)
        controller.setDefuzzifier(CentroidMethod(sampleCount = 100))

        val outputs = controller.evaluate(mapOf("TEMPERATURE" to temperature, "HUMIDITY" to humidity))
        return outputs.getValue("FAN_SPEED")
    }

    /**
     * Washing machine: load (kg) + dirt (0-100) -> wash duration (minutes).
     */
    fun washingMachine(load: Double, dirt: Double): Double {
        val controller = BasicFuzzyController()

        val loadVar = LinguisticVariable("LOAD")
        val small = loadVar.addSet("small", TrapezoidalMembershipFunction(0.0, 0.0, 2.0, 4.0))
        val large = loadVar.addSet("large", TrapezoidalMembershipFunction(3.0, 6.0, 10.0, 10.0))
        controller.addVariable(loadVar, VariableRole.INPUT)

        val dirtVar = LinguisticVariable("DIRT")
        val light = dirtVar.addSet("light", TriangularMembershipFunction(0.0, 0.0, 50.0))
        val heavy = dirtVar.addSet("heavy", TriangularMembershipFunction(50.0, 100.0, 100.0))
        controller.addVariable(dirtVar, VariableRole.INPUT)

        val duration = LinguisticVariable("DURATION", universe = Interval(0.0, 120.0))
        val short = duration.addSet("short", TrapezoidalMembershipFunction(0.0, 0.0, 20.0, 40.0))
        val normal = duration.addSet("normal", TriangularMembershipFunction(30.0, 60.0, 90.0))
        val long = duration.addSet("long", TrapezoidalMembershipFunction(80.0, 100.0, 120.0, 120.0))
        controller.addVariable(duration, VariableRole.OUTPUT)

        controller.addRule(small and light, short)
        controller.addRule(large or heavy, long)
        controller.addRule(small and heavy, normal)
        controller.addRule(large and light, normal)
        controller.setDefuzzifier(CentroidMethod(sampleCount = 120))

        val outputs = controller.evaluate(mapOf("LOAD" to load, "DIRT" to dirt))
        return outputs.getValue("DURATION")
    }
}
