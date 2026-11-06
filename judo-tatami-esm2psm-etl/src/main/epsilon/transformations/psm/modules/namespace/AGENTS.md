# AGENTS.md — esm2psm ETL namespace module

| File | Purpose |
|---|---|
| `namespace.etl` | Base namespace mapping other ETL modules extend. `@abstract CreateNamedElement` copies `name`/`documentation`; `@abstract CreateNamespaceElement` appends target to `s.eContainer.getPSMEquivalent().elements`. Adds `CreateModel`, `CreatePackage`, and `@lazy` synthetic package rules building `_generated_navigations`, `_default_transferobjecttypes`, `_extension` under the model. |
