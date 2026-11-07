## 1. Make createTargetWithId/createTargetWithRawId atomic

- [x] 1.1 Update `createTargetWithId` to build the ID string and call `ctx.createTarget(targetType, id)` instead of `createTarget()` + `setElementId()`
- [x] 1.2 Update `createTargetWithRawId` to call `ctx.createTarget(targetType, rawId)` instead of `createTarget()` + `ctx.setElementId()`

## 2. Fix OperationBody discriminator ordering

- [x] 2.1 Locate all call sites in `OperationRules.java` that call `executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", entityType)` where `entityType` comes from iterating a collection
- [x] 2.2 Sort the entity types by their ESM XMI ID (via `TransformationHelper.getEsmId()`) before iterating

## 3. Verify

- [x] 3.1 Run `./mvnw test -P modules -pl judo-tatami-esm2psm -Dtest=Esm2PsmEtlZetaComparisonTest#compareXmiIds -Djudo.test.comparison.xmiIds=true` and confirm 0 differences
- [x] 3.2 Run full test suite `./mvnw test -P modules -pl judo-tatami-esm2psm` and confirm all 118 tests pass
