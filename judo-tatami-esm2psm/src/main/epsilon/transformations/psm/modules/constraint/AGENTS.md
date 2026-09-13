# AGENTS.md — esm2psm ETL constraint module

| File | Purpose |
|---|---|
| `invariantConstraint.etl` | Declares the single rule `CreateInvariantConstraint` (`ESM!InvariantConstraint` → `JUDOPSM!InvariantConstraint`, extends `CreateNamedElement`), id `(esm/<id>)/InvariantConstraint`. Takes its `expression` from `CreateLogicalExpressionTypeForInvariantConstraint` in `../derived/expressionType.etl` and appends itself to `s.eContainer.getPSMEquivalent().constraints`, so the constrained element must have a PSM equivalent already. Unguarded — every ESM invariant constraint reaches PSM. |
