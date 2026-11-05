# operation-body-discriminator-ordering Specification

## Purpose
TBD - created by archiving change fix-exact-xmi-id-matching. Update Purpose after archive.
## Requirements
### Requirement: OperationBody discriminator chain is deterministic and matches ETL
Zeta rules that iterate entity types and call `CreateDefaultMappedTransferObjectTypeForEntity` (which triggers OperationBody discriminated clones) SHALL iterate in a deterministic order sorted by ESM XMI ID, matching ETL's containment-tree traversal order.

#### Scenario: compareXmiIds passes with 0 differences
- **WHEN** `Esm2PsmEtlZetaComparisonTest#compareXmiIds` is run with `-Djudo.test.comparison.xmiIds=true`
- **THEN** the test passes with 0 XMI ID differences (previously 2 on OperationBody)

#### Scenario: Discriminator chain segments are in consistent order
- **WHEN** an `OperationBody` is discriminated by multiple entity type calls
- **THEN** the discriminators appear in lexicographic XMI-ID order in both ETL and Zeta outputs

