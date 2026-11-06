# `PsmWorkflowDefaultPsmModelTrackerConfiguration.java`

Metatype OCD "PSM Transformation Workflow Model Tracker configuration" read by `PsmWorkflowDefaultPsmModelTracker`.
Declares `transformationContextRegistrationServiceFilter()` (default `(implementation=default)`, becomes the `transformationContextRegistrationService.target` of each spawned process), `sqlDialect()` (`hsqldb`), `validateModels`, `saveCompletedModels`, `saveFailedModels`, `outputDirectory`.
Plus `ignorePsm2Asm`/`ignorePsm2Measure`/`ignoreAsm2Expression`/`ignoreAsm2Query` (default `true`)/`ignoreAsm2Rdbms`/`ignoreAsm2Script`/`ignoreRdbms2Liquibase`/`ignoreScript2Operation`.
Has no `enableMetrics` or `stringMaxLength` — those exist only on the process OCD.

Tracker forwards only `ignore*` keys set explicitly on its component properties; an unset `ignoreAsm2Query` leaves the process OCD default (`true`). See change: persisted-query-model.
