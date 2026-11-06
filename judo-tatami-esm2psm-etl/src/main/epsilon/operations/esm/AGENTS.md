# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/operations/esm`

Fan-out point for the per-concern ESM operation libraries (actor, data, derived,
type, measure, service, namespace). Each concern lives in its own subdirectory
with its own `AGENTS.md`.

| File | Purpose |
|---|---|
| `_importAll.eol` | Single import that loads every ESM operation library. Pulls `actor/_importActor.eol`, `data/_importData.eol`, `derived/_importDerived.eol`, `type/_importType.eol`, `measure/_importMeasure.eol`, `service/_importService.eol`, `namespace/_importNamespace.eol`. A new concern directory stays invisible to ETL rules until its `_import*.eol` is listed here. |
