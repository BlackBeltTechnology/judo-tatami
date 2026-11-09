## ADDED Requirements

### Requirement: Deterministic Zeta ESM to PSM output

The Zeta ESM → PSM transformation SHALL produce a byte-identical PSM model for the same ESM input, independent of the JVM process, the parallel flag and rule-execution order.

#### Scenario: Same ESM transformed in two JVM processes
- **WHEN** the same serialized ESM model (Northwind, or rackinspect when available) is transformed in two separate JVM processes
- **THEN** the serialized PSM models are byte-identical

#### Scenario: Parallel request equals sequential output
- **WHEN** the same ESM model is transformed once with `parallel=false` and once with `parallel=true`
- **THEN** the serialized PSM models are byte-identical

### Requirement: Canonical PSM containment order

After the rule pass and before XMI ids are applied, every multi-valued containment list of the PSM SHALL be stable-sorted by the document position of the element's ESM source (from the trace, or from the first `(esm/<id>)` segment of its rule-based id), then rule-based id, then `name`, then EClass name. Elements without a resolvable source SHALL sort last. Lists SHALL NOT be sorted by name first, so order-significant lists keep their modeled order.

#### Scenario: Modeled order of query ordering members is kept
- **WHEN** a mapped transfer object type with sortable attributes produces its `_OrderingAttribute<Name>` enumeration
- **THEN** the enumeration members (and their ordinals) follow the ESM attribute order, as in ETL

#### Scenario: Canonical order does not re-traverse the ESM model
- **WHEN** the canonical order is computed while another pipeline step (esm2ui) reads the same ESM model
- **THEN** it uses the source element list already collected for the transformation and does not iterate the ESM resource set again
