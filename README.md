# KMPFuzzy

[![CI](https://github.com/Valtiel/KMPFuzzy/actions/workflows/ci.yml/badge.svg)](https://github.com/Valtiel/KMPFuzzy/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-blue?logo=kotlin)
![Platforms](https://img.shields.io/badge/platforms-JVM%20%7C%20iOS-informational)
![License](https://img.shields.io/badge/license-MIT-green)

**Kotlin Multiplatform fuzzy-logic library** — linguistic variables, membership functions, rules, and defuzzification for building Mamdani fuzzy controllers. The engine is pure `commonMain` code, so the exact same logic runs on **iOS and Android** (and JVM, and any other Kotlin target) from a single shared module.

KMPFuzzy is the third member of a family: [`EasyFuzzy`](https://github.com/Valtiel/EasyFuzzy) (Java, the original) → [`SwiftyFuzzy`](https://github.com/Valtiel/SwiftyFuzzy) (Swift) → **`KMPFuzzy`** (Kotlin Multiplatform). Same design, three ecosystems.

## Requirements

- Kotlin 2.1+
- JDK 17+ (build)
- Gradle 8.5+
- For iOS targets: Xcode + macOS

## Targets

`jvm`, `iosX64`, `iosArm64`, `iosSimulatorArm64`. All logic lives in `commonMain` — add more targets (`js`, `android`, `linuxX64`, …) by adding one line in `kmpfuzzy/build.gradle.kts`.

## Installation

Not yet published to Maven Central. Two options:

**A. Composite build** — clone next to your project and add to `settings.gradle.kts`:

```kotlin
includeBuild("../KMPFuzzy")
```

**B. JitPack** — add the repo and dependency:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories { maven("https://jitpack.io") }
}

// build.gradle.kts (a Kotlin Multiplatform or JVM module)
commonMain.dependencies {
    implementation("com.github.Valtiel:KMPFuzzy:0.1.0")
}
```

## Usage

Create a controller, add input/output variables with their fuzzy sets, add rules, choose a defuzzifier, then `evaluate`.

### Example: Thermostat (temperature + humidity → fan speed)

```kotlin
import io.github.valtiel.kmpfuzzy.*

val controller = BasicFuzzyController()

// Input: temperature
val temp = LinguisticVariable("TEMPERATURE")
val cold = temp.addSet("cold", TrapezoidalMembershipFunction(0.0, 0.0, 60.0, 68.0))
val comfy = temp.addSet("comfortable", GaussianMembershipFunction(mean = 72.0, sigma = 3.0))
val hot = temp.addSet("hot", TrapezoidalMembershipFunction(78.0, 85.0, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY))
controller.addVariable(temp, VariableRole.INPUT)

// Input: humidity
val humidity = LinguisticVariable("HUMIDITY")
val dry = humidity.addSet("dry", TriangularMembershipFunction(0.0, 0.0, 50.0))
val humid = humidity.addSet("humid", TrapezoidalMembershipFunction(50.0, 80.0, 100.0, 100.0))
controller.addVariable(humidity, VariableRole.INPUT)

// Output: fan speed (explicit universe recommended for outputs)
val fan = LinguisticVariable("FAN_SPEED", universe = Interval(0.0, 100.0))
val off = fan.addSet("off", TrapezoidalMembershipFunction(0.0, 0.0, 20.0, 40.0))
val medium = fan.addSet("medium", TriangularMembershipFunction(30.0, 50.0, 70.0))
val high = fan.addSet("high", TrapezoidalMembershipFunction(60.0, 80.0, 100.0, 100.0))
controller.addVariable(fan, VariableRole.OUTPUT)

// Rules — idiomatic Kotlin infix (FuzzyOp.and(cold, dry) also works)
controller.addRule(cold and dry, off)
controller.addRule(comfy, medium)
controller.addRule(hot and humid, high)
controller.addRule(hot, high)
controller.setDefuzzifier(CentroidMethod(sampleCount = 100))

val outputs = controller.evaluate(mapOf("TEMPERATURE" to 78.0, "HUMIDITY" to 65.0))
println("Fan speed: ${outputs.getValue("FAN_SPEED")}%")
```

### Rule syntax

```kotlin
cold and dry           // min
hot or humid           // max
hot.complement()       // 1 - x   (or FuzzyOp.not(hot))
hot.very()             // concentration (x^2)
humid.fairly()         // dilation (x^0.5)
FuzzyOp.and(cold, dry) // SwiftyFuzzy-style operators
```

### Modifiers & defuzzifiers

`CentroidMethod` (default), `MeanOfMaximaMethod`, `SmallestOfMaximaMethod`, `LargestOfMaximaMethod` — each takes an optional `sampleCount`.

Two runnable demos ship in `FuzzyDemos`: `thermostat(...)` and `washingMachine(...)`.

## API overview

| Concept | Types |
| --- | --- |
| Membership | `MembershipFunction`, `TriangularMembershipFunction`, `TrapezoidalMembershipFunction`, `RectangularMembershipFunction`, `GaussianMembershipFunction` |
| Variables | `LinguisticVariable`, `FuzzySet`, `Interval` |
| Rule terms | `FuzzyTerm`, `FuzzyAnd`, `FuzzyOr`, `FuzzyNot`, `Hedge`, `FuzzyOp`, `and`/`or`/`very`/`fairly`/`complement` |
| Rules | `Rule` (optional weight) |
| Roles | `VariableRole` (`INPUT` / `OUTPUT`), `addVariable`, `inputVariables`, `outputVariables` |
| Defuzzification | `Defuzzifier`, `CentroidMethod`, `MeanOfMaximaMethod`, `SmallestOfMaximaMethod`, `LargestOfMaximaMethod` |
| Controller | `BasicFuzzyController`, `evaluate(inputs, outputLabels?)` |
| Diagnostics | `currentDegreesOfMembership`, `effectiveFiringStrength`, `EvaluationTrace`, `lastEvaluation` |
| Errors | `DuplicateSetLabelError`, `InvalidMembershipFunctionError`, `UnknownVariableError`, `InvalidUniverseError` |

## Building & testing

```bash
gradle allTests     # runs common tests on every target (JVM + iOS simulator)
gradle jvmTest      # JVM only
gradle build
```

> This repo ships without the binary `gradle/wrapper/gradle-wrapper.jar`. Run `gradle wrapper --gradle-version 8.11.1` once (or just open the project in IntelliJ IDEA / Android Studio) to generate the `./gradlew` wrapper. CI uses a pinned Gradle directly.

## License

[MIT](LICENSE) © 2026 César Rosales (Valtiel)
