## Context

After the `merge-create-target-with-id` refactor, the XMI ID exact-match comparison reveals 2 remaining differences — both on `OperationBody` clones. Investigation shows two independent root causes.

**Root cause 1 — non-atomic ID assignment in helpers**

`createTargetWithId` currently does:
```java
T t = ctx.createTarget(targetType);      // auto-ID assigned (wrong one)
setElementId(t, source, suffix, ctx);    // ID overwritten
```
Between these two lines there is a window where parallel rules can read the interim auto-generated ID. `TransformationContext` already provides `ctx.createTarget(type, id)` which sets the ID atomically at creation time.

**Root cause 2 — non-deterministic discriminator chain ordering for OperationBody**

ETL is `@lazy @greedy`: when multiple rules call `s.equivalent("CreateOperationBody")` for the same operation, Epsilon creates discriminated clones in the order calls arrive. ETL processes operations via deterministic containment-tree iteration, so entity type A → B → C is always the same order. Zeta processes them through rule engine dispatch which may deliver entity types in a different order (e.g., B → C → A), producing a different discriminator chain: `_(A)_(B)_(C)` vs `_(B)_(C)_(A)`.

The fix is to sort the entity types by their ESM XMI ID (a stable string) before triggering the `CreateDefaultMappedTransferObjectTypeForEntity` calls.

## Goals / Non-Goals

**Goals:**
- Eliminate the race window in `createTargetWithId`/`createTargetWithRawId`.
- Make OperationBody discriminator chains deterministic and matching ETL.
- `compareXmiIds` passes with 0 differences.

**Non-Goals:**
- Changing the ID format or the discriminated-ID architecture in `TransformationContext`.
- Fixing parallel execution ordering globally (only the specific OperationBody callsite).

## Decisions

**Use `ctx.createTarget(type, id)` in helpers**

The overload exists and its Javadoc explicitly describes it as the solution to the race window. No new API needed.

```java
// Before
T t = ctx.createTarget(targetType);
setElementId(t, source, suffix, ctx);

// After
String id = "(esm/" + getEsmId(source) + ")/" + suffix;
return ctx.createTarget(targetType, id);
```

Same for `createTargetWithRawId`:
```java
return ctx.createTarget(targetType, rawId);
```

**Sort entity types by XMI ID before discriminated calls**

The sort key is the ESM XMI ID of the entity type (via `getEsmId()`), which is a stable `_abc123`-style string. Lexicographic sort is sufficient and matches the implicit ETL tree order (which is containment-order by ID allocation sequence in the ESM model).

## Risks / Trade-offs

- [Risk] Sorting by XMI ID may not exactly match ETL's containment-tree order for all models.
  → Mitigation: Run `compareXmiIds` on the Northwind model to verify. If still mismatched, switch to sorting by element path/containment position.

- [Risk] `ctx.createTarget(type, id)` internally calls `createTarget(type)` first then overrides — same sequence, but within the framework's own lock. If the framework doesn't hold a lock between creation and ID set, the window is merely smaller.
  → Mitigation: Read `TransformationContext.createTarget(Class, String)` source (already done: it calls `setElementIdInternal` immediately after creation in the same method, no lock release between them).
