# Tasks

Module-level slice of the master change `persisted-query-model` (judo-ng `openspec/changes/persisted-query-model`,
folded into feature branch `feature/JNG-6349_AddZetaValidatiob`), group 4, rank 9. Every build goes through
`./project.py`, never raw `mvn` at the root.

## 1. judo-tatami workflow — query stage and save

- [x] 1.1 `WorkflowHelper.createAsm2QueryWork`, wired in `AbstractTatamiPipelineWorkflow` sequentially **after** the
      parallel ASM transformation block, skipped when psm2asm is ignored or by `asm2QueryOutputPredicate()`, which lives in `WorkflowHelper` next to
      `asm2ExpressionOutputPredicate()`.
- [x] 1.2 `DefaultWorkflowSetupParameters.ignoreAsm2Query` (default `false`).
- [x] 1.3 `DefaultWorkflowSave` writes `<name>-query.model` last, after ASM, measure and expression model, and only
      when the expression model was saved; it deletes a stale one when it writes the ASM without it.
- [x] 1.4 A `judo-tatami-workflow-maven-plugin` parameter `ignoreAsm2Query` (default `false`) on
      `DefaultWorkflowMojo`, `EsmDefaultWorkflowMojo` and `PsmDefaultWorkflowMojo`.
- [x] 1.5 Verify: workflow tests for written, deleted and disabled; with `ignoreAsm2Expression` the stage is skipped
      with a WARN; the `-expression.model` and `-query.model` saved by one run reload from disk with every
      expression reference resolved; the workflow-built artifact equals (`QueryIndex` equality) a build from the
      saved files.

## 2. judo-tatami workflow-osgi and Karaf features

- [x] 2.1 `judo-tatami-workflow-osgi`: `PsmWorkflowProcess` defaults `ignoreAsm2Query=true` (configuration
      property on `PsmWorkflowProcessConfiguration`, and on `PsmWorkflowDefaultPsmModelTrackerConfiguration`, whose
      `ignore*` keys `PsmWorkflowDefaultPsmModelTracker` forwards).
- [x] 2.2 `judo-tatami-karaf-features`: define a `judo-tatami-asm2query` feature modelled on its
      `judo-tatami-asm2expression` feature (bundle at `${judo-tatami-base-version}`), plus a `judo-tatami-meta-query`
      feature modelled on `judo-tatami-meta-asm`; `judo-tatami-workflow` depends on `judo-tatami-asm2query`, as on
      `judo-tatami-asm2expression`. The platform's `judo-platform-karaf-features` defines its own copy (D9).
- [x] 2.3 Verify: the Karaf features resolve; a workflow-osgi test shows no query stage by default.

## 3. Documentation

- [x] 3.1 Spec deltas `workflow`, `workflow-maven-plugin`, `workflow-osgi` and `karaf-features` (judo-tatami), plus
      `AGENTS.md` rows (`See change: persisted-query-model`). Verify: `openspec validate` in the store.

## 4. Tests (folded from test-plan.md)

- [x] Add unit test: legacy workflow writes the query file — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: Northwind ESM, default `DefaultWorkflowSetupParameters` / `PsmDefaultWorkflow` run + `DefaultWorkflowSave` / the output dir holds `NorthwindDemo-query.model` next to `NorthwindDemo-asm.model` and `NorthwindDemo-expression.model` (test-plan #TP-1)
- [x] Add unit test: one query file for several dialects — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: Northwind, dialects `hsqldb` then `hsqldb,postgresql` / workflow run + save / exactly 1 `*-query.model` in both runs (test-plan #TP-6)
- [x] Add unit test: expression model content unchanged by the stage — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: Northwind, run A with stage on, run B with `ignoreAsm2Query=true` / save both / `NorthwindDemo-expression.model` of A and B are `EqualityHelper`-equal (content; xmi:ids ignored) (test-plan #TP-9)
- [x] Add unit test: stale query file deleted when ASM rewritten — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: save dir already holding a query artifact / run with `ignoreAsm2Query=true` (writes ASM) / no `*-query.model` exists after the save (test-plan #TP-11)
- [x] Add unit test: query file untouched when no ASM written — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: save dir holding a query artifact / run with `ignorePsm2Asm=true` (writes no ASM) / the artifact untouched (same mtime and size) (test-plan #TP-12)
- [x] Add unit test: workflow-built artifact equals boot build from files — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: Northwind workflow run / `QueryIndex` from the in-memory workflow artifact vs a build from the saved ASM + measure files / `QueryIndex` equal per key (aliases, `Target.index` and root order ignored) (test-plan #TP-22)
- [x] Add unit test: expression model absent: stage skipped — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: Northwind, `ignoreAsm2Expression=true`, query stage on / workflow run + save / the run succeeds; WARN "expression model missing"; no `*-query.model` (test-plan #TP-55)
- [x] Add unit test: same-run expression + query files reload resolved — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: Northwind workflow run saved by `DefaultWorkflowSave` / load `-asm`, `-expression` and `-query.model` from disk into fresh `ResourceSet`s / 0 unresolved; every `QueryModelInfo` expression reference is an object of the reloaded expression resource (test-plan #TP-57)
- [x] Add unit test: PsmWorkflowProcess stage off by default — copy harness glue from runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/PsmDefaultWorkflowTest.java (TP-48: judo-tatami-workflow-osgi has no src/test, see test-plan "New infra"); Triple: in-Karaf `PsmWorkflowProcess` default configuration / process run / no `QueryModel` in the context (test-plan #TP-48)
