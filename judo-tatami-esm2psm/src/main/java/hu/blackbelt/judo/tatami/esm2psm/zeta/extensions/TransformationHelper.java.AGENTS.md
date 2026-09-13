# `TransformationHelper.java`

Static helper used by the Zeta ESM → PSM rules (and by EOL via
`Native("hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper")`).
Its whole reason to exist is ETL-compatible XMI ids: Zeta's auto-generated ids are
containment paths (`parentId/Feature/index`), ETL's are rule-based
(`(esm/<source-id>)/<RuleSuffix>`), and traces, model comparison and downstream
PSM→ASM lookups all key on the ETL shape.

**Id helpers**

- `getEsmId(EObject)` — source id used as the `(esm/…)` prefix.
- `setElementId(target, source, suffix[, ctx])` — the standard rule-target id.
- `setNestedElementId(target, source, parentSuffix, childSuffix[, ctx])`.
- `setDiscriminatedElementId(target, source, ruleName, …)`.
- `setXmiId(element, id[, ctx])` — raw write through `XMLResource`.
- `normalizeCompoundImplId(baseId, subClassId)` — collects the paren-wrapped segments
  of an inherited `OperationBody` id, appends `subClassId`, sorts alphabetically and
  rejoins, so a multi-level inherited implementation gets the same id regardless of
  which parent transfer object type was processed first.

**Creation helpers**

`createAndRegister`, `createAndRegisterWithRuleName`, `createTargetWithId`,
`createTargetWithRawId`, `createForNamespaceElement`, `createForNamedElement` — create
a PSM element and register it with the context under an explicit id/rule name.

**Containment helpers**

`synchronizedAdd(EList, element)`, `addToPackage`, `addToNamespace`,
`addPackageToModel`, `addPackageToPackage`, `addOperationToEntity`,
`addOperationToTransferObject`, `addOperationToActor` — parallel-safe additions into
PSM containers.

**Contracts a caller can violate**

- Every rule target, every `@Lazy` rule result, and everything made with `ctx.create()`
  needs an explicit `setElementId(...)`. Skip it and the element falls back to a
  containment-derived id, which silently breaks trace resolution and ETL/Zeta
  comparison.
- Deeply nested children (cardinalities, input/output parameters, fault parameters)
  and contained expressions are the documented exception: they inherit
  `parentId + "/" + CapitalizedFeatureName + "/" + index` and must not be id'd by hand.
- Additions into shared `EList`s go through `synchronizedAdd`/`addTo*`; raw `add` races
  under parallel transformation.
