## Why

JNG-6431. Two Zeta ESM → PSM runs on the same ESM model produced different PSM models: on rackinspect the saved PSM differed in ~3300 lines between two JVM runs (Northwind: ~800), almost all element reordering, plus a few XMI ids that encode a list position. Every downstream model and generated source inherited the noise, so generated-code diffs were unreadable and before/after comparisons (found while verifying JNG-6430) were impossible. Run-to-run ids also undermine traces, model comparison and incremental DB diffs, which key on XMI ids.

Root causes:
- The rule pass appends targets to shared containment lists in rule-execution order, which follows hash-ordered iteration over model objects inside the engine (identity hashes differ per JVM process; within one JVM repeated runs happened to agree). The parallel request runs sequentially (`effectiveParallel`), so this is not thread timing.
- `applyPendingXmiIds` pass 2 gives every element without an explicit id `<ancestor id>/<Feature>/<index>` from its current list position. Rule targets fell into it because Zeta rules missed ETL's `setId` calls:
  - `CreateExportOperationForRelation` set no id at all (ETL: `(esm/<id>)/ExportOperationForRelation` + `/Input`, `/Input/Cardinality`, `/Output`, `/Output/Cardinality`);
  - `CreateInPlaceUnboundOperation` built its parameters inline without ids (and with fault cardinality hard-coded to 1..1), while the `CreateParameter` rule's result for those parameters was never attached.

## What Changes

- New `Esm2PsmCanonicalOrder`: right after the rule pass and before XMI ids are applied, stable-sorts every multi-valued containment list of the PSM by (1) ESM document position of the element's source — from the trace, or from the `(esm/<id>)` segment of its rule-based id for elements a rule creates inline —, (2) rule-based id, (3) name, (4) EClass name. Modeled order of order-significant lists (enumeration members, orderings, attributes, parameters) is kept; nothing is sorted alphabetically first.
- `CreateExportOperationForRelation` sets the five ETL ids (new `SUFFIX_EXPORT_OPERATION_FOR_RELATION*` constants).
- `CreateExportTransferOperationForRelation` nested ids use the ETL suffixes (`ExportTransferOperationForRelation/...`) instead of `CreateExportTransferOperationForRelation/...`.
- `CreateInPlaceUnboundOperation` takes input/output/faults from `CreateParameter` (ETL parity: ids `(esm/<param>)/Parameter` + `/CardinalityForParameter`, fault cardinality from the ESM parameter).
- `applyPendingXmiIds` warns about every id derived from a containment position; `Esm2PsmZeta#getLastPositionalIds` exposes them.
- Test `EsmAccesspoint2PsmAccesspointTest.testCreateExposedGraph` selected "any TO whose name contains X" (document-order dependent); it now matches the exact name.

## Capabilities

### Modified Capabilities
- `esm2psm`: output is deterministic (canonical containment order).
- `zeta-xmi-id-parity`: no rule target gets a containment-position id; export/in-place operation ids match ETL.

## Impact

- One-time output change for Zeta ESM → PSM users: element order in the PSM (and therefore in generated code following list order) and the ids of the formerly positional elements.
- ETL/Zeta comparison tests unchanged and green (structural, XMI id, quick compare).
- Not covered (follow-up): psm2asm / asm2expression / asm2query output still differs run to run — mostly because those models use random EMF UUIDs as XMI ids (rackinspect: 53% of ASM, 100% of expression and query ids). esm2ui output order also still varies. measure and keycloak models are now identical.
- Found, pre-existing, not fixed: reading some ESM features (dynamic `DataFeature.inherited`) lazily allocates EMF object storage, so concurrent ESM readers (esm2psm ‖ esm2ui in the parallel pipeline block) can race (`ArrayIndexOutOfBoundsException` in `MinimalEObjectImpl.dynamicGet`). The canonical order reuses the already collected source list instead of re-traversing the ESM model to avoid widening that window.
