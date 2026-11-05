## 1. Add helpers to TransformationHelper

- [x] 1.1 Add `createTargetWithId(ctx, targetType, source, suffix)` static method
- [x] 1.2 Add `createTargetWithRawId(ctx, targetType, rawId)` static method

## 2. Replace call sites in rule files

- [x] 2.1 Replace all `createTarget` + `setElementId` pairs in `ActorRules.java`
- [x] 2.2 Replace all `createTarget` + `setElementId` pairs in `DataRules.java`
- [x] 2.3 Replace all `createTarget` + `setElementId` pairs in `MeasureRules.java`
- [x] 2.4 Replace all `createTarget` + `setElementId` pairs in `NamespaceRules.java` (use `createTargetWithRawId` for raw-string sites)
- [x] 2.5 Replace all `createTarget` + `setElementId` pairs in `TypeRules.java`
- [x] 2.6 Replace all `createTarget` + `setElementId` pairs in `OperationRules.java`
- [x] 2.7 Replace all `createTarget` + `setElementId` pairs in `ExpressionTypeRules.java`

## 3. Verify

- [x] 3.1 Run `./mvnw test -P modules -pl judo-tatami-esm2psm` and confirm all tests pass
