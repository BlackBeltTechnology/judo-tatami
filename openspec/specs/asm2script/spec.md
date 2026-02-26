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
