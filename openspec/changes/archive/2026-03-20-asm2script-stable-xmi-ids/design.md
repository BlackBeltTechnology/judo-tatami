## Context

`AsmJclExtractor.extractScripts()` iterates ASM operations with a `script` annotation body and creates one `Script` + one `OperationBinding` per operation. Both are added directly to `scriptResourceSet.getResources().get(0).getContents()`. At this point the resource is an `XMLResource` and IDs can be set via `((XMLResource) resource).setID(obj, id)`.

The stable key for each script is:

```
key = typeName.getNamespace() + "::" + typeName.getName() + "#" + operationName
```

This is unique within one ASM model because two operations on the same class with the same name would be a metamodel constraint violation.

## Goals / Non-Goals

**Goals:**
- Root elements (`Script`, `OperationBinding`) get deterministic XMI IDs.
- All nested containment elements also get deterministic IDs derived from their position in the containment tree.
- IDs are stable across JVM runs and build environments.

**Non-Goals:**
- Changing the Script metamodel.
- Setting IDs on cross-reference (non-containment) targets — only containment children.
- Zeta path (not yet implemented; will follow same pattern when built).

## Decisions

**Root ID format**

```
Script:           (asm/namespace::TypeName#operationName)/Script
OperationBinding: (asm/namespace::TypeName#operationName)/OperationBinding
```

Uses the same `(source/key)/RuleName` convention already established in esm2psm IDs. Parentheses + source qualifier make it unambiguous and grep-friendly.

**Inner element IDs — containment-path**

For each containment child at feature `f` at position `i` (0-based for multi-valued):
```
multi-valued:  parentId + "/" + featureName + "." + i
single-valued: parentId + "/" + featureName
```

This mirrors EMF's own intrinsic URI fragment format so the IDs are predictable and consistent with what other tools expect.

**Where the code lives**

A new static utility method `assignContainmentIds(EObject root, String rootId, XMLResource resource)` in `AsmJclExtractor` (or extracted to a separate `ScriptXmiIdAssigner` class if reuse is expected). Called once per `Script` and once per `OperationBinding` right after they are added to the resource.

**Resource access**

The resource is obtained from the element itself after it has been added: `(XMLResource) root.eResource()`. Must be called after `getContents().add(root)` so the element has a resource.

## Risks / Trade-offs

- [Risk] If a `Script` tree contains cross-references to objects outside the containment tree, those external objects do not get IDs from this walk — but that is correct; we only ID containment children.
  → Mitigation: The recursive walk checks `eContainmentFeature()` / uses `getEContainments()` to only follow containment references.

- [Risk] Multi-valued containment index is position-based, so reordering children would change IDs.
  → Mitigation: The JCL builder builds trees deterministically from the parsed script body, so child order is stable for the same input.
