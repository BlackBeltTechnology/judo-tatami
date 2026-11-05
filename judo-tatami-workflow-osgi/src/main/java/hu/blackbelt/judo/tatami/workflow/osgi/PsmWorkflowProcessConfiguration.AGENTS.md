# `PsmWorkflowProcessConfiguration.java`

Metatype OCD "PSM Transformation Workflow Process configurations" bound to `PsmWorkflowProcess`.
Superset of the tracker OCD: adds `enableMetrics()` (default true), `stringMaxLength()` (65536) and `ignoreAsm2Keycloak()`, and drops `transformationContextRegistrationServiceFilter` (the tracker injects that as a service target property instead).
`sqlDialect()` defaults to `hsqldb` and selects the single dialect the run produces.