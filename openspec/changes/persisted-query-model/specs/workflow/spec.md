## ADDED Requirements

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

## MODIFIED Requirements

### Requirement: Model saving

`DefaultWorkflowSave` SHALL save all output models to the specified destination directory.

#### Scenario: Save all models
- **GIVEN** a completed `TransformationContext` with output models and a destination `File`
- **WHEN** `DefaultWorkflowSave.saveModels()` is called with the dialect list
- **THEN** all models (PSM, ASM, Measure, Expression, Query, Script, RDBMS per dialect, Liquibase per dialect, Keycloak) are saved to the destination
