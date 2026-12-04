# asm2script Specification

## Purpose

Transforms Architecture Specific Models (ASM) into Script models by extracting JCL (JUDO Code Language) code from ASM elements. This produces a script representation used by the downstream `script2operation` step to generate compilable Java operation classes.

## Architecture

- `Asm2Script` — Static entry point; accepts `Asm2ScriptParameter` (builder) with `asmModel`, `measureModel`, and `scriptModel`. Uses `AsmJclExtractor` internally to extract scripts from ASM annotations.
- `Asm2ScriptWork` — Extends `AbstractTransformationWork`; integrates into the workflow engine via `TransformationContext`.
- `Asm2ScriptTranformationSerivce` — OSGi `@Component` for automatic transformation when ASM + Measure model pairs are registered.
- `Asm2ScriptTransformationModelServiceTracker` — Extends `AbstractModelPairTracker<AsmModel, MeasureModel>`; detects model pair registration and triggers transformation.
## Requirements
### Requirement: ASM to Script transformation

The system SHALL extract JCL code from ASM model elements and produce a `ScriptModel`.

#### Scenario: Successful extraction
- **GIVEN** a valid `AsmModel` containing JCL annotations and a `MeasureModel`
- **WHEN** `Asm2Script.executeAsm2Script()` is called
- **THEN** a `ScriptModel` is produced with script entries corresponding to ASM operations

### Requirement: Workflow engine integration

`Asm2ScriptWork` SHALL read `AsmModel` and `MeasureModel` from `TransformationContext` and write the resulting `ScriptModel` back.

#### Scenario: Context-based execution
- **GIVEN** a `TransformationContext` containing `AsmModel` and `MeasureModel`
- **WHEN** `Asm2ScriptWork.execute()` is invoked
- **THEN** the resulting `ScriptModel` is stored in the context

### Requirement: OSGi model pair tracking

The system SHALL automatically trigger transformation when both `AsmModel` and `MeasureModel` with matching names are registered in the OSGi service registry.

#### Scenario: Paired model registration
- **GIVEN** the bundle is active and `Asm2ScriptTransformationModelServiceTracker` is watching
- **WHEN** an `AsmModel` and `MeasureModel` with the same name are registered
- **THEN** `install()` is called and the ASM-to-Script transformation executes

### Requirement: One Java implementation, run once in every mode
`Asm2ScriptWork` SHALL call the Java implementation (`Asm2Script.executeAsm2Script`) exactly once in `ETL`, `ZETA`
and `DUAL` mode, SHALL log it at INFO as the Java implementation, and SHALL NOT log a fallback. Exceptions from the
implementation SHALL propagate. `DUAL` mode SHALL log at DEBUG that the stage has one implementation.

#### Scenario: Default ZETA mode
- **GIVEN** an ASM and a measure model in the context
- **WHEN** `Asm2ScriptWork` runs in its default mode
- **THEN** the script model is populated
- **AND** the INFO line "Executing ASM to Script (Java implementation)" is logged once
- **AND** no WARN or ERROR line containing "falling back" is logged

#### Scenario: ETL and DUAL mode
- **WHEN** `Asm2ScriptWork` runs in `ETL` and in `DUAL` mode on the same models
- **THEN** both script models have the same content count as the ZETA one
- **AND** no Zeta comparison WARN is logged

