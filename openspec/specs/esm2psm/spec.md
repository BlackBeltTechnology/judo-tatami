# esm2psm Specification

## Purpose

Transforms Editor Specific Models (ESM) into Platform Specific Models (PSM) using Eclipse Epsilon EOL scripts. This is the first step in the JUDO transformation pipeline, lowering editor-level abstractions to platform-level representations.

## Architecture

- `Esm2Psm` — Static entry point for the transformation; accepts `Esm2PsmParameter` (builder) with `esmModel`, `psmModel`, `stringMaxLength`, `scriptUri`, `createTrace`, `parallel`, `useCache`, and generation flags (`generateActors`, `generateOperations`, `generateBehaviours`, `generateTransferObjectTypes`, `generateDefaultTransferObjectTypes`).
- `Esm2PsmWork` — Extends `AbstractTransformationWork`; integrates into the workflow engine. Accepts `TransformationContext` and an optional script URI.
- `Esm2PsmTransformationTrace` — Implements `TransformationTrace`; tracks source-to-target element mappings for traceability. Supports serialization via `save(OutputStream)` and deserialization via `resolveEsm2PsmTrace()`.
- `Esm2PsmTransformationService` — OSGi `@Component` for automatic transformation when ESM models are registered.
- `Esm2PsmTransformationEsmModelTracker` — Extends `AbstractModelTracker<EsmModel>`; detects ESM model registration in OSGi and triggers transformation.
- Epsilon scripts reside in `src/main/epsilon/` and are packaged under `tatami/` in the JAR. Key scripts include `_importAll.eol`, type-specific operations, accessor generators, and constraint handlers.
## Requirements
### Requirement: ESM to PSM transformation execution

The system SHALL transform a valid ESM model into a corresponding PSM model using Epsilon EOL scripts.

#### Scenario: Successful transformation with default parameters
- **GIVEN** a valid `EsmModel` and an empty `PsmModel`
- **WHEN** `Esm2Psm.executeEsm2PsmTransformation()` is called with the models
- **THEN** the `PsmModel` is populated with platform-specific elements corresponding to the ESM input

#### Scenario: Transformation with custom string max length
- **GIVEN** a valid `EsmModel` with string attributes
- **WHEN** transformation is executed with `stringMaxLength` set to a custom value
- **THEN** string attributes in the resulting PSM model respect the configured maximum length

### Requirement: Transformation trace creation

The system SHALL optionally produce a transformation trace mapping ESM elements to PSM elements. The trace format depends on the transformation mode: Zeta produces JSON-format traces, ETL produces XMI-format traces.

#### Scenario: Trace creation enabled
- **GIVEN** `createTrace` is set to `true` in `Esm2PsmParameter`
- **WHEN** transformation completes successfully
- **THEN** an `Esm2PsmTransformationTrace` is produced and stored in the `TransformationContext`

#### Scenario: Trace serialization (ETL)
- **GIVEN** a completed `Esm2PsmTransformationTrace` produced by ETL transformation
- **WHEN** `save(OutputStream)` is called
- **THEN** the trace is serialized as XMI to the output stream and can be restored via `fromModelsAndTrace()`

#### Scenario: Trace serialization (Zeta)
- **GIVEN** a completed `Esm2PsmTransformationTrace` produced by Zeta transformation
- **WHEN** `save(OutputStream)` is called
- **THEN** the trace is serialized as JSON to the output stream and can be restored via `fromModelsAndTrace()`

### Requirement: Workflow engine integration

The `Esm2PsmWork` class SHALL integrate with the workflow engine via `AbstractTransformationWork`.

#### Scenario: Execution within workflow
- **GIVEN** a `TransformationContext` containing an `EsmModel`
- **WHEN** `Esm2PsmWork.execute()` is invoked by the `WorkFlowEngine`
- **THEN** the transformation runs and stores the resulting `PsmModel` and optional trace back into the context

### Requirement: Generation flag control

The system SHALL support selectively enabling or disabling generation of actors, operations, behaviours, transfer object types, and default transfer object types.

#### Scenario: Skip actor generation
- **GIVEN** `generateActors` is set to `false`
- **WHEN** transformation executes
- **THEN** actor elements are not generated in the PSM output

### Requirement: OSGi service activation

The `Esm2PsmTransformationService` SHALL automatically trigger transformation when an ESM model is registered in the OSGi service registry.

#### Scenario: Model registration triggers transformation
- **GIVEN** the OSGi bundle is active and `Esm2PsmTransformationService` is registered
- **WHEN** an `EsmModel` service is registered
- **THEN** `install(EsmModel)` is called and the ESM-to-PSM transformation executes

