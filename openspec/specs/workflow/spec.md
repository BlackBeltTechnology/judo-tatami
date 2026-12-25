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
- **THEN** all models (PSM, ASM, Measure, Expression, Query, Script, RDBMS per dialect, Liquibase per dialect, Keycloak) are saved to the destination

### Requirement: Precondition checking

`CheckWork` SHALL validate that required input models exist before a transformation step executes.

#### Scenario: Missing prerequisite model
- **GIVEN** a `CheckWork` with a predicate checking for `AsmModel` presence
- **WHEN** no `AsmModel` exists in the `TransformationContext`
- **THEN** `CheckWork.call()` returns a `WorkReport` with status `FAILED`

### Requirement: Query model stage

The workflow SHALL run an ASM→Query stage (`WorkflowHelper.createAsm2QueryWork()`) sequentially after the parallel ASM transformation block, never concurrently with the other ASM steps, and put the resulting `QueryModel` into the `TransformationContext`.

#### Scenario: Stage runs after the ASM block
- **GIVEN** `runInParallel` is `true` and no ignore flag is set
- **WHEN** the workflow executes
- **THEN** the ASM→Query stage starts only after ASM→Expression, ASM→Script, ASM→RDBMS and ASM→Keycloak have finished
- **AND** the `TransformationContext` contains a `QueryModel`

#### Scenario: Expression model unchanged by the stage
- **GIVEN** two runs of the same model, one with the stage enabled and one with `ignoreAsm2Query=true`
- **WHEN** both `-expression.model` files are saved
- **THEN** the two expression models are equal in content (`xmi:id` values ignored)

### Requirement: Query stage skip rules

The ASM→Query stage SHALL be skipped when `ignoreAsm2Query` or `ignorePsm2Asm` is `true`, when the run has no `ExpressionModel`, or when `asm2QueryOutputPredicate()` (in `WorkflowHelper`, next to `asm2ExpressionOutputPredicate()`) finds a `QueryModel` already in context; a missing `ExpressionModel` SHALL log a WARN and produce no artifact.

#### Scenario: Expression model absent
- **GIVEN** `ignoreAsm2Expression` is `true` and the query stage is enabled
- **WHEN** the workflow executes and saves
- **THEN** the run succeeds, a WARN states that the expression model is missing and no `*-query.model` is written

#### Scenario: Stage disabled
- **GIVEN** `ignoreAsm2Query` is `true`
- **WHEN** the workflow executes
- **THEN** no `QueryModel` is put into the `TransformationContext`

### Requirement: Query stage configuration flag

`DefaultWorkflowSetupParameters` SHALL provide an `ignoreAsm2Query` flag whose default is `false`.

#### Scenario: Default parameters
- **GIVEN** default `DefaultWorkflowSetupParameters`
- **WHEN** a PSM workflow runs and saves
- **THEN** the output directory holds `NorthwindDemo-query.model` next to `NorthwindDemo-asm.model` and `NorthwindDemo-expression.model`

#### Scenario: One query file for several dialects
- **GIVEN** `dialectList` is `hsqldb` in one run and `hsqldb,postgresql` in another
- **WHEN** each run saves its models
- **THEN** each output directory holds exactly one `*-query.model`

### Requirement: Query model save order and stale delete

`DefaultWorkflowSave` SHALL write `<name>-query.model` last, after the ASM, measure and expression models, only when the expression model was saved, and SHALL delete an existing query file when it writes the ASM without a `QueryModel`.

#### Scenario: Stale query file deleted
- **GIVEN** the destination already holds a `*-query.model` and the run has `ignoreAsm2Query=true`
- **WHEN** `DefaultWorkflowSave` writes the ASM model
- **THEN** no `*-query.model` exists in the destination after the save

#### Scenario: Query file untouched without ASM
- **GIVEN** the destination holds a `*-query.model` and the run has `ignorePsm2Asm=true`
- **WHEN** `DefaultWorkflowSave` runs without writing an ASM model
- **THEN** the query file is untouched (same modification time and size)

#### Scenario: Reload of the saved files
- **GIVEN** a workflow run saved by `DefaultWorkflowSave`
- **WHEN** the `-asm`, `-expression` and `-query.model` files are loaded from disk into fresh `ResourceSet`s
- **THEN** there are 0 unresolved references and every `QueryModelInfo` expression reference is an object of the reloaded expression resource

#### Scenario: Workflow-built equals boot-built
- **GIVEN** a workflow run and its saved ASM and measure files
- **WHEN** the `QueryIndex` of the in-memory workflow artifact is compared with a build from the saved files
- **THEN** the two `QueryIndex` instances are equal per key (aliases, `Target.index` and root order ignored)

### Requirement: PSM is validated after esm2psm
When `validateModels` is `true`, the legacy workflow SHALL validate the PSM model after the esm2psm stage and before
psm2asm, for ESM input and for PSM input, in parallel and in sequential mode. A PSM validation error SHALL fail the
workflow before any ASM model is produced. `validateModels=false` SHALL run no PSM validation. JSL input
(`judo-tatami-jsl` workflow) is out of scope.

#### Scenario: Sequential mode, ESM input
- **GIVEN** an ESM model, `validateModels=true` and `runInParallel=false`
- **WHEN** the workflow runs
- **THEN** PSM validation runs once, after esm2psm and before psm2asm
- **AND** the workflow report is `COMPLETED`

#### Scenario: Parallel mode, ESM input
- **GIVEN** an ESM model, `validateModels=true` and `runInParallel=true`
- **WHEN** the workflow runs
- **THEN** PSM validation runs in a "PSM Validations" phase after "Parallel ESM Transformations" and before "Parallel PSM Transformations"
- **AND** the "Parallel Validations" phase no longer contains it

#### Scenario: PSM input
- **GIVEN** a PSM model, `validateModels=true`
- **WHEN** the workflow runs
- **THEN** PSM validation runs exactly once, before psm2asm

#### Scenario: Validation disabled
- **GIVEN** `validateModels=false`
- **WHEN** the workflow runs
- **THEN** no PSM validation work runs and the outputs are unchanged

#### Scenario: Invalid PSM
- **GIVEN** a PSM with a real embedded cycle and `validateModels=true`
- **WHEN** the workflow runs
- **THEN** the workflow fails (`Transformation failed`) and the context holds no `AsmModel`

