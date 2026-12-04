# esm-validation Specification

## Purpose

Validates ESM (Editor Specific Model) structures for correctness and completeness before they enter the transformation pipeline. Catches model errors early to prevent downstream transformation failures.

## Architecture

- `EsmValidationWork` — Extends `AbstractTransformationWork`; reads the `EsmModel` from `TransformationContext` and runs Epsilon-based validators against it.
## Requirements
### Requirement: ESM model validation

The system SHALL validate ESM models using Epsilon validation rules and report errors.

#### Scenario: Valid model
- **GIVEN** a structurally correct `EsmModel` in the `TransformationContext`
- **WHEN** `EsmValidationWork.execute()` is invoked
- **THEN** validation passes without errors

#### Scenario: Invalid model
- **GIVEN** an `EsmModel` with structural errors
- **WHEN** `EsmValidationWork.execute()` is invoked
- **THEN** validation fails and the `WorkReport` status is `FAILED` with error details

### Requirement: No false fallback in ZETA mode
`EsmValidationWork`, `Esm2PsmWork` and `ExpressionValidationOnEsmWork` SHALL NOT keep a fallback path for an
`UnsupportedOperationException` that their Zeta implementation never throws, and SHALL NOT log that they fall back to
Epsilon or ETL in ZETA mode. The DUAL helper `Esm2Psm` (ETL artifact) keeps its true "falling back to ETL" line.

#### Scenario: ESM validation in ZETA mode
- **GIVEN** a test classpath without `judo-tatami-esm-validation-etl`
- **WHEN** `EsmValidationWork` runs in ZETA mode on the Northwind ESM
- **THEN** the Java ESM validator runs
- **AND** no "falling back to Epsilon" line is logged and no `EtlEngineMissingException` is thrown

#### Scenario: esm2psm in ZETA mode
- **GIVEN** a test classpath without `judo-tatami-esm2psm-etl`
- **WHEN** `Esm2PsmWork` runs in ZETA mode on the Northwind ESM
- **THEN** the PSM model is produced and no "falling back" line is logged

#### Scenario: Expression validation on ESM in ZETA mode
- **GIVEN** a test classpath without `judo-tatami-expression-esm-validation-etl`
- **WHEN** `ExpressionValidationOnEsmWork` runs in ZETA mode on the Northwind ESM
- **THEN** the Java validation runs and no "falling back to Epsilon" line is logged

