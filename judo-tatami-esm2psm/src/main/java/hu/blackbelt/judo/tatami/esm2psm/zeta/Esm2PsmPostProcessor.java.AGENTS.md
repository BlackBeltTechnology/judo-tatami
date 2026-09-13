# `Esm2PsmPostProcessor.java`

The Zeta equivalent of the ETL transformation's `post` block: everything that
cannot be expressed as a per-element rule because it needs the finished PSM model.

**Key exports**

- `Esm2PsmPostProcessor(TransformationContext ctx, EsmModel, PsmModel, boolean
  generateDefaultTransferObjectTypes, boolean generateBehaviours)` — the only
  constructor.
- `execute()` — the only public method. Runs three phases in order: transfer object
  type inheritance for every ESM `TransferObjectType`, then
  `fixOperationBehaviourOwners()`, then `fixEnumerationOrdinals()`.

**Inheritance phase**

For each ESM `TransferObjectType`, copies from parent to descendant:

- attributes (`copyAttributes`), including re-binding `StaticData` into a
  `DataProperty` on the mapped child, creating one when absent,
- relations (`copyRelations`), with the same `StaticNavigation` →
  `NavigationProperty` treatment,
- operations (`copyOperations`) — except the behaviours in `NON_CLONEABLE_BEHAVIOURS`
  (`REFRESH`, `UPDATE_INSTANCE`, `VALIDATE_UPDATE`, `DELETE_INSTANCE`,
  `GET_PRINCIPAL`, `GET_METADATA`, `GET_TEMPLATE`); a cloned `UnboundOperation` has
  `initializer` forced to `false`,
- `QueryCustomizer` relations and `QueryOrdering` members, the latter only when both
  parent and subclass actually have sortable attributes.

**Contracts a caller can violate**

- Element order is load-bearing. `getAllOfType` keeps `getAllContents` document order
  and descendants are re-sorted by their index in that list, because Epsilon's
  `allInstances()` order determines the generated ids. Feeding elements in another
  order changes the output ids.
- Every copied element gets a compound XMI id `(<ORIGINAL_ID>)_(<SUBCLASS_ID>)`,
  applied to nested parameters, cardinalities, behaviours and faults too. Operation
  body discriminators are sorted first so the id stays stable across multiple
  inheritance levels.
- A copy must be added to its container before its id is set — the element needs a
  resource for the id to stick.
- Runs against a PSM model the main Zeta pass already produced; it resolves parents
  through `ctx.executeParentRule(...)` and assumes that context is still live.
