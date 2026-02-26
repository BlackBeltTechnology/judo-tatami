# workflow Specification

## Purpose

Orchestrates the full model transformation pipeline by composing individual transformation steps into sequential and parallel workflows. Manages shared state via `TransformationContext`, collects metrics, and supports conditional execution of transformation steps.

## Architecture

- `AbstractTatamiPipelineWorkflow` — Abstract base class holding `TransformationContext`, `DefaultWorkflowSetupParameters`, and `WorkflowMetrics`. Provides `startDefaultWorkflow()` which builds the complete transformation flow and executes it via `WorkFlowEngine`. Subclasses implement `loadModels()`.
- `DefaultWorkflow` / `EsmDefaultWorkflow` — Concrete workflows that load an ESM model as the pipeline starting point.
- `PsmDefaultWorkflow` — Concrete workflow that loads a PSM model, skipping the ESM→PSM step.
- `DefaultWorkflowSetupParameters` — Lombok `@Builder` configuration class with `ignore*` flags for each transformation step, RDBMS naming/prefix configuration, generation flags, `dialectList`, `runInParallel`, `enableMetrics`, `useCache`, `stringMaxLength`, `validateModels`.
- `WorkflowHelper` — Factory/utility class that creates `Work` instances for each transformation step and provides model accessors (`getEsmRoot()`, `getPsmRoot()`, `getAsmRoot()`, `getRdbmsRoot(dialect)`). Also provides output predicates (`esm2PsmOutputPredicate()`, etc.) for `ConditionalFlow` checks.
- `CheckWork` — Implements `Work`; wraps a `Supplier<Boolean>` to validate preconditions. Returns `COMPLETED` on success, `FAILED` otherwise.
- `DefaultWorkflowSave` — Static utility for saving all output models to a destination directory.
- `WorkflowMetrics` — Interface extending `MetricsCollector` with methods for invocation counts, completion counts, failure counts, and execution times.
- `DefaultWorkflowMetricsCollector` — Concrete metrics implementation.

### Execution Flow

`startDefaultWorkflow()` builds a workflow from `ConditionalFlow` steps:
1. Validation (ESM, PSM) — conditional on `validateModels`
2. ESM→PSM — conditional on `!ignoreEsm2Psm`
3. PSM→ASM, PSM→Measure — conditional on respective ignore flags
4. ASM→Expression, ASM→Keycloak, ASM→Script, ASM→RDBMS (per dialect) — parallel or sequential based on `runInParallel`
5. Script→Operation, RDBMS→Liquibase (per dialect) — final generation steps

Each `ConditionalFlow` first runs a `CheckWork` to verify the prerequisite model exists, then either executes the transformation or falls through with a `NoOpWork`.

## Requirements

### Requirement: Complete pipeline orchestration

The system SHALL execute the full transformation pipeline from source model to all target artifacts.

#### Scenario: ESM-based full pipeline
- **GIVEN** a valid `EsmModel` and `DefaultWorkflowSetupParameters` with no ignore flags
- **WHEN** `EsmDefaultWorkflow.startDefaultWorkflow()` is called
- **THEN** all transformation steps execute in order and a `WorkReport` with status `COMPLETED` is returned

#### Scenario: PSM-based pipeline (skip ESM→PSM)
- **GIVEN** a valid `PsmModel` and `DefaultWorkflowSetupParameters`
- **WHEN** `PsmDefaultWorkflow.startDefaultWorkflow()` is called
- **THEN** the pipeline starts from PSM→ASM, skipping ESM→PSM

### Requirement: Selective step execution

The system SHALL support disabling individual transformation steps via `ignore*` flags.

#### Scenario: Skip ASM to RDBMS
- **GIVEN** `ignoreAsm2Rdbms` is `true` in parameters
- **WHEN** the workflow executes
- **THEN** the ASM→RDBMS transformation and downstream RDBMS→Liquibase are not executed

### Requirement: Parallel execution

The system SHALL support parallel execution of independent transformation steps when `runInParallel` is `true`.

#### Scenario: Parallel ASM transformations
- **GIVEN** `runInParallel` is `true`
- **WHEN** the workflow reaches ASM-level transformations
- **THEN** ASM→Expression, ASM→Script, ASM→RDBMS, and ASM→Keycloak execute in parallel

### Requirement: Multi-dialect RDBMS support

The system SHALL execute RDBMS and Liquibase transformations for each dialect in the `dialectList`.

#### Scenario: Multiple database dialects
- **GIVEN** `dialectList` contains `["hsqldb", "postgresql"]`
- **WHEN** the workflow executes
- **THEN** ASM→RDBMS and RDBMS→Liquibase execute once for each dialect

### Requirement: Metrics collection

The system SHALL collect execution metrics when `enableMetrics` is `true`.

#### Scenario: Metrics tracking
- **GIVEN** `enableMetrics` is `true`
- **WHEN** the workflow completes
- **THEN** `WorkflowMetrics` reports invocation counts, completion counts, failure counts, and execution times for each step

### Requirement: Model saving

`DefaultWorkflowSave` SHALL save all output models to the specified destination directory.

#### Scenario: Save all models
- **GIVEN** a completed `TransformationContext` with output models and a destination `File`
- **WHEN** `DefaultWorkflowSave.saveModels()` is called with the dialect list
- **THEN** all models (PSM, ASM, Measure, Expression, Script, RDBMS per dialect, Liquibase per dialect, Keycloak) are saved to the destination

### Requirement: Precondition checking

`CheckWork` SHALL validate that required input models exist before a transformation step executes.

#### Scenario: Missing prerequisite model
- **GIVEN** a `CheckWork` with a predicate checking for `AsmModel` presence
- **WHEN** no `AsmModel` exists in the `TransformationContext`
- **THEN** `CheckWork.call()` returns a `WorkReport` with status `FAILED`
