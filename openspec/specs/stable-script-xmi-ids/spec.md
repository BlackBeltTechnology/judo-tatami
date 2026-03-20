# stable-script-xmi-ids Specification

## Purpose
TBD - created by archiving change asm2script-stable-xmi-ids. Update Purpose after archive.
## Requirements
### Requirement: Script root elements receive deterministic XMI IDs
After `AsmJclExtractor.extractScripts()` creates and adds a `Script` and its `OperationBinding` to the script resource, both elements SHALL have XMI IDs set on the `XMLResource` before the method returns. The IDs SHALL be derived solely from `typeName.getNamespace()`, `typeName.getName()`, and `operationName`.

#### Scenario: Script ID is stable across runs
- **WHEN** `extractScripts()` is called on the same ASM model twice
- **THEN** the `Script` element for each operation has the same XMI ID in both runs
- **THEN** the `OperationBinding` element for each operation has the same XMI ID in both runs

#### Scenario: Script ID format follows convention
- **WHEN** an operation named `updateOrder` on type `northwind::services::OrderService` is processed
- **THEN** its `Script` XMI ID equals `(asm/northwind::services::OrderService#updateOrder)/Script`
- **THEN** its `OperationBinding` XMI ID equals `(asm/northwind::services::OrderService#updateOrder)/OperationBinding`

### Requirement: All containment-tree elements receive deterministic XMI IDs
Every EObject reachable from a `Script` or `OperationBinding` via containment references SHALL have a deterministic XMI ID assigned on the `XMLResource`. The ID SHALL be the parent's ID plus the containment feature name and position index.

#### Scenario: Nested element ID is derived from containment path
- **WHEN** a `Script` has a `ScriptBlock` as its `body` feature
- **THEN** the `ScriptBlock` XMI ID equals `<scriptRootId>/body`

#### Scenario: Indexed containment uses dot-separated index
- **WHEN** a `ScriptBlock` has 3 statements in its `statements` multi-valued feature
- **THEN** the first statement's XMI ID equals `<blockId>/statements.0`
- **THEN** the second statement's XMI ID equals `<blockId>/statements.1`
- **THEN** the third statement's XMI ID equals `<blockId>/statements.2`

#### Scenario: No auto-generated UUID IDs remain
- **WHEN** a Script model is saved to XMI after `extractScripts()`
- **THEN** no element in the Script or OperationBinding containment tree has an ID matching the pattern `^_[A-Za-z0-9]{20,}$` (EMF auto-UUID format)

