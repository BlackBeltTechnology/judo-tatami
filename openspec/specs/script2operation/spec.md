# script2operation Specification

## Purpose

Generates Java operation classes from a Script model, compiles them at runtime using the Java Embedded Compiler, and packages the compiled classes into an OSGi bundle (JAR) with proper manifest and SCR descriptors. This is the final code generation step in the pipeline.

## Architecture

- `Script2Operation` — Static entry point; accepts `Script2OperationParameter` (builder) with `scriptModel` and `metricsCollector`. Returns an `InputStream` representing the generated OSGi bundle JAR. Internally uses `Script2JavaGenerator` for code generation, Java Embedded Compiler for compilation, and TinyBundle for OSGi packaging.
- `Script2OperationWork` — Extends `AbstractTransformationWork`; integrates into workflow. Provides static helpers: `putOperationStream()`, `getOperationStream()`, `verifyOperationStream()` for managing the operation bundle in `TransformationContext`.
- `Script2OperationService` — OSGi `@Component` that installs generated bundles into the OSGi framework via `BundleContext`.
- `Script2OperationScriptModelTracker` — Extends `AbstractModelTracker<ScriptModel>`.
- Constants: `SCRIPT_COMPILE` and `SCRIPT_PACKAGE` for metrics tracking phases.
## Requirements
### Requirement: Java code generation from Script model

The system SHALL generate compilable Java source files from Script model entries.

#### Scenario: Successful generation
- **GIVEN** a valid `ScriptModel` containing operation definitions
- **WHEN** `Script2Operation.executeScript2OperationGeneration()` is called
- **THEN** Java source files are generated corresponding to each script operation

### Requirement: Runtime compilation

The system SHALL compile generated Java source files using the Java Embedded Compiler.

#### Scenario: Successful compilation
- **GIVEN** generated Java source files with no compilation errors
- **WHEN** the `compile()` method processes the source map
- **THEN** bytecode class files are produced for all source files

### Requirement: OSGi bundle packaging

The system SHALL package compiled classes into an OSGi-compliant JAR with manifest headers and SCR descriptors.

#### Scenario: Bundle creation
- **GIVEN** compiled class files and a generated `pom.xml`
- **WHEN** `generateBundle()` is called
- **THEN** an `InputStream` is returned containing a valid OSGi JAR bundle

### Requirement: Workflow context integration

`Script2OperationWork` SHALL store the generated bundle `InputStream` in the `TransformationContext`.

#### Scenario: Operation stream storage and verification
- **GIVEN** a completed `Script2OperationWork` execution
- **WHEN** `getOperationStream(context)` is called
- **THEN** the stored `InputStream` is returned
- **AND** `verifyOperationStream(context)` returns `true`

### Requirement: OSGi runtime installation

`Script2OperationService` SHALL install the generated bundle into the running OSGi framework.

#### Scenario: Bundle installation
- **GIVEN** a generated operation bundle `InputStream`
- **WHEN** `install(ScriptModel, BundleContext)` is called
- **THEN** the bundle is installed and started in the OSGi container

### Requirement: One Java implementation, run once in every mode
`Script2OperationWork` SHALL call the Java implementation (`Script2Operation.executeScript2OperationGeneration`)
exactly once in `ETL`, `ZETA` and `DUAL` mode, SHALL log it at INFO as the Java implementation, and SHALL NOT log a
fallback or a Zeta comparison. `DUAL` mode SHALL log at DEBUG that the stage has one implementation.

#### Scenario: Default ZETA mode
- **GIVEN** the script model of a Northwind ASM in the context
- **WHEN** `Script2OperationWork` runs in its default mode
- **THEN** the operation bundle stream is stored in the context
- **AND** the INFO line "Executing Script to Operation (Java implementation)" is logged once
- **AND** no WARN line containing "falling back" is logged

#### Scenario: DUAL mode
- **WHEN** `Script2OperationWork` runs in `DUAL` mode
- **THEN** the Java implementation runs once
- **AND** no Zeta comparison WARN is logged

