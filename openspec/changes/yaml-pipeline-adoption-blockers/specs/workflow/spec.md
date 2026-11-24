## ADDED Requirements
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
