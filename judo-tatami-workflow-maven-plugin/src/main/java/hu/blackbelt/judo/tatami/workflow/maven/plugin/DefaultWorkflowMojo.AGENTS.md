# `DefaultWorkflowMojo.java`

Goal `default-workflow`, `@Mojo(defaultPhase = COMPILE, requiresDependencyResolution = COMPILE)`,
extends `AbstractMojo`.

Resumes a partially-built model set instead of transforming from scratch: every pipeline artifact
(`esm`, `psm`, `asm` + `psm2AsmTrace`, `measure` + `psm2MeasureTrace`, `expression`, `script`,
`keycloak` + `asm2KeycloakTrace`, `operation`, and per-dialect `dialects` entries) is an optional
URL parameter; whatever is supplied is loaded into a single `TransformationContext` through
`WorkflowHelper` before `DefaultWorkflow.startDefaultWorkflow()` runs the remaining steps.

Exports:

- `execute()` — builds a `URLClassLoader` first (project compile classpath + plugin artifacts +
  plugin `ClassRealm` URLs) and installs it as the thread context classloader; without this the
  Epsilon/EMF transformers are invisible to the plugin realm. Then loads models, assembles
  `DefaultWorkflowSetupParameters` from the ~45 `@Parameter` fields, runs the workflow, and calls
  `DefaultWorkflowSave.saveModels(context, destination, dialectList)`.
- `getArtifact(String url)` — accepts a plain path or an `mvn:` coordinate; a `!` suffix names an
  entry inside the resolved archive and is extracted via `getFileFromArchive`.
- `getFileFromArchive(File, String)` — extracts one entry to a temp file from `.jar`/`.zip`,
  `.tgz`/`.tar.gz`, `.bz2`/`.tar.bzip2`; any other extension raises `IOException`. Returns `null`
  when the entry is absent.
- `getArtifactResult(String url)` — resolves via Aether `RepositorySystem`; unresolvable coordinate
  becomes `MojoExecutionException`.
- `getStreamOf(ResourceSet, Class<T>)` — streams all contents of a resource set filtered by type.

Contracts a caller can violate:

- `psm` overrides `esm`: when both are given, `modelName`/`modelVersion` end up taken from the PSM
  root, because the PSM load runs second.
- `asm` is only loaded when `ignorePsm2AsmTrace` is true or `psm2AsmTrace` is set; same pairing for
  `measure`/`psm2MeasureTrace` and `keycloak`/`asm2KeycloakTrace`. Supplying the model without its
  trace and without the matching `ignore*Trace` flag silently skips the load.
- A `dialects` entry loads its RDBMS model only when both `rdbms` and `asm2rdbmsTrace` are set.
- Models are still written when the workflow throws `IllegalStateException` (or whenever
  `saveModels` is true); the original execution error is rethrown afterwards as
  `MojoFailureException`, so a save failure never masks it.
- `rdbmsTablePrefix`/`rdbmsColumnPrefix`/`rdbmsForeignKeyPrefix`/`rdbmsInverseForeignKeyPrefix`/
  `rdbmsJunctionTablePrefix` are trimmed and stripped of `-` before reaching the workflow.
- `useCache` declares `defaultValue = "false"` but the field initialiser is `true`; the field wins
  when the parameter is not set explicitly in the POM.
- `ignoreAsm2Query` (default `false`) switches the query stage off; with the stage on `-query.model` is saved next to the expression model. A preloaded `expression` is not extracted in this run, so the stage skips with a WARN for it (same parameter on `EsmDefaultWorkflowMojo`, `PsmDefaultWorkflowMojo`). See change: persisted-query-model.
