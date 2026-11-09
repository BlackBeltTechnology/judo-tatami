## 1. Ids

- [x] 1.1 `CreateExportOperationForRelation`: set ETL ids for operation, input, input cardinality, output, output cardinality (new suffix constants)
- [x] 1.2 `CreateExportTransferOperationForRelation`: nested ids use ETL suffixes
- [x] 1.3 `CreateInPlaceUnboundOperation`: parameters from the `CreateParameter` rule (ids + fault cardinality as ETL)
- [x] 1.4 `applyPendingXmiIds`: warn on containment-position ids, expose `getLastPositionalIds()`

## 2. Order

- [x] 2.1 `Esm2PsmCanonicalOrder`: stable sort of all multi-valued containment lists (source position → id → name → EClass), run between rule pass and id application
- [x] 2.2 Source positions from the collected source list (no second ESM traversal) and from the `(esm/<id>)` id segment for inline-created elements

## 3. Tests

- [x] 3.1 `Esm2PsmZetaDeterminismTest`: Northwind and rackinspect (if present) transformed in two separate JVMs → byte-identical PSM; no positional ids; sequential = parallel request
- [x] 3.2 Verified the test fails without the canonical order (Northwind 5261, rackinspect 45797 differing PSM lines)
- [x] 3.3 `EsmAccesspoint2PsmAccesspointTest`: exact-name match instead of document-order-dependent `contains`
- [x] 3.4 `judo-tatami-esm2psm` (11) and `judo-tatami-esm2psm-etl` (113, incl. ETL/Zeta structural + XMI id comparison) green

## 4. Verification

- [x] 4.1 rackinspect pipeline, 4 parallel + 1 sequential runs: PSM, measure, keycloak models and SDK sources byte-identical
- [x] 4.2 Follow-up ticket JNG-6432: psm2asm / asm2expression / asm2query UUID ids + order, esm2ui order
