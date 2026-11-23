# AGENTS.md — `judo-tatami-script2operation/src/main/java/hu/blackbelt/judo/tatami/script2operation`

Generators and workflow works compiling Script models into Java classes and packaging them into OSGi operation bundles.

| File | Purpose |
| --- | --- |
| `Script2Operation.java` | Compiles `ScriptModel` scripts to Java and packages classes into an OSGi bundle stream; exports `script2OperationParameter()` and `executeScript2OperationGeneration(Script2OperationParameter)`. → see `Script2Operation.AGENTS.md` |
| `Script2OperationService.java` | OSGi declarative services component managing lifecycle of compiled script operation bundles. Exports component lifecycle `@Activate void activate(BundleContext)`, `install(ScriptModel, BundleContext)`, and `uninstall(ScriptModel)`. Tracks installed bundles in an internal map keyed by `ScriptModel`. |
| `Script2OperationWork.java` | Workflow transformation work wrapping script-to-operation bundle generation with dual-mode execution (`EPSILON`, `ZETA`, or `DUAL`). Exports static context helpers `putOperationStream`, `getOperationStream`, `verifyOperationStream`, and override `execute()`. Requires `ScriptModel` in `TransformationContext` and deposits the resulting bundle `InputStream` under key `script2Operation:output`. Every mode (`ETL`/`ZETA`/`DUAL`) runs `executeJava` once (`executeScript2OperationGeneration`); INFO "Executing Script to Operation (Java implementation)", DEBUG in `DUAL`; exceptions propagate; no Zeta stub call, no fallback. See change: yaml-pipeline-adoption-blockers. |
| `Script2OperationZeta.java` | Alternative Zeta Java transformation executor for converting `ScriptModel` instances into executable operation bundle streams. Exports parameter builder `script2OperationZetaParameter()` and static method `executeScript2OperationTransformation(Script2OperationZetaParameter)`. Throws `UnsupportedOperationException` until Zeta code generator dependencies are connected. |
