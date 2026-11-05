## Why

`AsmJclExtractor.extractScripts()` creates `Script` and `OperationBinding` model elements without setting XMI IDs. EMF auto-generates random UUID-based IDs on save, meaning every transformation run produces a different XMI file. This breaks incremental builds, traceability, and any downstream system that resolves elements by ID.

## What Changes

- After creating each `Script` and `OperationBinding` in `AsmJclExtractor.extractScripts()`, set deterministic XMI IDs derived from the fully-qualified type name and operation name.
- Recursively walk the containment tree of each root element to assign containment-path-based XMI IDs to all nested elements (ScriptBlock, statements, expressions, inputs, outputs, etc.).
- Add a static utility method `ScriptXmiIds.assignIds(EObject root, String rootId, XMLResource resource)` that performs the recursive ID assignment.

## Capabilities

### New Capabilities
- `stable-script-xmi-ids`: Utility that assigns deterministic, reproducible XMI IDs to Script model elements based on their containment path rooted at a key derived from `typeName.namespace + "::" + typeName.name + "#" + operationName`.

### Modified Capabilities

## Impact

- `AsmJclExtractor.java` in `judo-meta-script/builder-jcl-asm/` — call ID assignment after each script/binding is created.
- New utility class `ScriptXmiIds.java` (or inline in `AsmJclExtractor`) in the same module.
- No change to the Script metamodel or downstream transformations — purely ID assignment.
