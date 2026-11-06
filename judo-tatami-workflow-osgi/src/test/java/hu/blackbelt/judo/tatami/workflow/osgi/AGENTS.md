# AGENTS.md — `judo-tatami-workflow-osgi/src/test/java/hu/blackbelt/judo/tatami/workflow/osgi`

Unit tests of the OSGi workflow components, run without a container (fields and annotation defaults instead of DS wiring).

| File | Purpose |
| --- | --- |
| `PsmWorkflowProcessQueryStageTest.java` | TP-48. Activates `PsmWorkflowProcess` directly (recording `TransformationContextRegistrationService`, Northwind PSM, configuration annotation through a `Proxy` answering declared defaults). Default configuration: expression model present, no `QueryModel` in the registered context; `ignoreAsm2Query=false` builds one; both OCDs default `ignoreAsm2Query` to `true`. First test source set of this module. See change: persisted-query-model. |
