## Why

The JUDO runtime builds its query model (`QueryFactory`) at boot, which is slow and not persisted like the other
models. The workflows in this module (`DefaultWorkflow` family, `judo-tatami-workflow-maven-plugin`, `PsmWorkflowProcess`) must
produce the persisted `<name>-query.model` next to the ASM, measure and expression models. This is the module-level
slice of the master change `openspec/changes/persisted-query-model` in the judo-ng superproject (tasks group 4,
rank 9); the builder itself lives in `judo-tatami-base/judo-tatami-asm2query`.

## What Changes

- `WorkflowHelper.createAsm2QueryWork()` creates the `Asm2QueryWork` stage; `AbstractTatamiPipelineWorkflow` runs it
  sequentially **after** the parallel ASM transformation block, never concurrently with the other ASM steps.
- The stage needs the run's `ExpressionModel`; without it (`ignoreAsm2Expression`) it is skipped with a WARN and writes
  no artifact. It is also skipped when `ignorePsm2Asm` is set or an `asm2QueryOutputPredicate` finds a `QueryModel`.
- New `DefaultWorkflowSetupParameters.ignoreAsm2Query` flag, default `false`.
- `DefaultWorkflowSave` writes `<name>-query.model` last (after ASM, measure and expression model), only when the
  expression model was saved, and deletes a stale query file when it writes the ASM without a `QueryModel`.
- `judo-tatami-workflow-maven-plugin`: new `ignoreAsm2Query` parameter on all three mojos.
- `judo-tatami-workflow-osgi`: `ignoreAsm2Query` defaults to `true` on `PsmWorkflowProcessConfiguration` and on
  `PsmWorkflowDefaultPsmModelTrackerConfiguration` (forwarded by the tracker as an `ignore*` key); the in-Karaf
  process builds no query stage by default.
- `judo-tatami-karaf-features`: a new `judo-tatami-asm2query` feature (and `judo-tatami-meta-query`), modelled on
  `judo-tatami-asm2expression` / `judo-tatami-meta-asm`; `judo-tatami-workflow` depends on it, as on
  `judo-tatami-asm2expression`. The platform's feature repository defines its own copy (master design D9).
- Folded unit tests TP-1, TP-6, TP-9, TP-11, TP-12, TP-22, TP-48, TP-55, TP-57.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `workflow`: asm2query stage, skip rules, `ignoreAsm2Query`, save order and stale delete.
- `workflow-maven-plugin`: `ignoreAsm2Query` mojo parameter.
- `workflow-osgi`: `PsmWorkflowProcess` defaults `ignoreAsm2Query=true` (also on the tracker configuration).
- `karaf-features`: the `judo-tatami-asm2query` feature, and the workflow feature's dependency on it.

## Impact

- Files: `judo-tatami-workflow` (`WorkflowHelper`, `AbstractTatamiPipelineWorkflow`, `DefaultWorkflowSetupParameters`,
  `DefaultWorkflowSave`), `judo-tatami-workflow-maven-plugin` mojos, `judo-tatami-workflow-osgi`
  (`PsmWorkflowProcess`, `PsmWorkflowProcessConfiguration`,
  `PsmWorkflowDefaultPsmModelTrackerConfiguration`), `judo-tatami-karaf-features` `feature.xml`, and the matching `AGENTS.md` rows.
- Dependencies: new dependency on `judo-tatami-asm2query` (judo-tatami-base, rank 7); the module stays at rank 9.
- BREAKING: none for callers; a saved model directory now additionally contains `<name>-query.model` unless
  `ignoreAsm2Query=true`. Models saved with `ignoreAsm2Expression` carry no query file.
- Rollback: set `ignoreAsm2Query=true` (no stage, no file) or revert the change; runtimes fall back to the boot build.
