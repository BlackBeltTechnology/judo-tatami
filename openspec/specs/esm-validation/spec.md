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
