## 1. Add containment-path ID assigner utility

- [x] 1.1 Add static method `assignContainmentIds(EObject root, String rootId, XMLResource resource)` in `AsmJclExtractor` (or a new `ScriptXmiIdAssigner` class) that: sets the root's ID to `rootId`, then recursively walks all containment children — using `featureName + "." + index` for multi-valued and `featureName` for single-valued — assigning IDs to every nested element

## 2. Call ID assignment in AsmJclExtractor

- [x] 2.1 After `scriptResourceSet.getResources().get(0).getContents().add(script)`, call `assignContainmentIds(script, rootId, xmlResource)` where `rootId = "(asm/" + typeName.getNamespace() + "::" + typeName.getName() + "#" + operationName + ")/Script"`
- [x] 2.2 After `scriptResourceSet.getResources().get(0).getContents().add(builder.build())`, call `assignContainmentIds(binding, rootId, xmlResource)` where `rootId = "(asm/" + typeName.getNamespace() + "::" + typeName.getName() + "#" + operationName + ")/OperationBinding"`

## 3. Verify

- [x] 3.1 Run `./mvnw test -P modules -pl judo-tatami-asm2script` and confirm tests pass
- [x] 3.2 Inspect a saved Script model (or add a test assertion) to confirm no auto-UUID IDs remain and IDs are stable across two consecutive runs
