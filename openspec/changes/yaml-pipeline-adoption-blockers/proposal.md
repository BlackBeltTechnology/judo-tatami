## Why
The legacy workflow (`DefaultWorkflow` family, `judo-tatami-workflow-maven-plugin`) validated the PSM only when the
PSM was a workflow input, so `validateModels=true` on ESM input never checked the PSM that esm2psm produced. Several
stages also log a fake "falling back" line for an `UnsupportedOperationException` that their Zeta implementation never
throws, and `asm2script` / `script2operation` call a placeholder Zeta stub before running the real Java code. This is
the module-level slice of the master change `openspec/changes/yaml-pipeline-adoption-blockers` in the judo-ng
superproject (tasks group 2, rank 9; design D6 and D8).

## What Changes
- `AbstractTatamiPipelineWorkflow`: `validatePsmWork` depends only on `validateModels`. Parallel mode runs it in a new
  "PSM Validations" phase after "Parallel ESM Transformations" and before "Parallel PSM Transformations"; sequential
  mode runs it right after esm2psm (`validateEsm, esm2psm, validatePsm, psm2asm, ...`).
- `Asm2ScriptWork` / `Script2OperationWork`: every transformation mode calls the Java implementation once
  (`executeJava`); the `executeZeta` / `executeDual` paths and the stub calls are gone. INFO logs
  "Executing ASM to Script (Java implementation)" / "Executing Script to Operation (Java implementation)"; DUAL adds a
  DEBUG line. Exceptions propagate.
- `EsmValidationWork`, `Esm2PsmWork`, `ExpressionValidationOnEsmWork`: the dead `UnsupportedOperationException` catch
  in `executeZeta` is removed. `Esm2Psm.java` (ETL helper, DUAL) keeps its true "falling back to ETL" line.
- `judo-tatami-workflow-maven-plugin-docs`: `validateModels` documents the PSM validation of ESM input and that ETL
  mode needs `judo-tatami-psm-validation-etl`. `judo-tatami-workflow-maven-plugin-test` runs the ESM executions with
  `validateModels=true`.
- Folded unit tests TP-7 ... TP-16, TP-32, TP-33.

## Capabilities
### New Capabilities
None.

### Modified Capabilities
- `workflow`: PSM validation after esm2psm, in both execution modes.
- `asm2script`: one Java implementation, run once in every mode.
- `script2operation`: one Java implementation, run once in every mode.
- `esm-validation`: no false fallback line in ZETA mode (also covers esm2psm and expression-on-ESM validation).

## Impact
- Behaviour change: `validateModels=true` on ESM input now fails on PSM validation errors. Set `validateModels=false`
  (the default) to defer. Rollback: revert this module's change; never revert `judo-meta-psm` D5 while keeping this one.
- Requires the `judo-meta-psm` change (D5, `EmbeddedOnBothSidesAreNotAllowed` only on real cycles).
