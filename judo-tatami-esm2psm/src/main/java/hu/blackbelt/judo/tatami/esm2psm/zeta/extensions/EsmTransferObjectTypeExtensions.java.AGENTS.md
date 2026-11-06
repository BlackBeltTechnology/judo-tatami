# `EsmTransferObjectTypeExtensions.java`

`@ExtensionMethod(hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)` — binds
mapping predicates and PSM equivalence onto every ESM `TransferObjectType`, including
`EntityType`, which extends it.

**Mapping predicates** (all `@Cached`)

- `isMapped(self)` — `self.getMapping() != null`.
- `getMappedEntity(self)` — the mapping target, but only when that target is an
  `EntityType`; otherwise `null`.
- `isRefreshSupported`, `isDeleteSupported`, `isGetTemplateSupported` — each is exactly
  `isMapped(self)`.
- `isUpdateSupported` — mapped AND at least one of `self.getAttributes()` has
  `!isReadOnly()`. Note it inspects only the type's own attributes, not inherited ones.

**PSM equivalence**

- `getPSMEquivalent(self, ctx)` — `@Cached`. Dispatches by kind to an explicit rule name:
  `CreateDefaultMappedTransferObjectTypeForEntity` for an `EntityType`,
  `CreateMappedTransferObjectType` when a mapping exists, otherwise
  `CreateUnmappedTransferObjectType`. Explicit rule names are used instead of
  `ctx.equivalent(...)` because PSM `MappedActorType` also extends `TransferObjectType`
  and a type-based lookup can return the actor type.
- `getPSMTransferObjectTypeEquivalent(self, ctx)` — same dispatch, un-`@Cached`, with a
  cache-pollution guard: it first probes `ctx.getElementResolutionCache().getByRule(self,
  ruleName)`, and for a mapped non-entity type discards a cached `MappedActorType` (logs
  `Cache pollution detected`) and re-executes the rule. If the rule itself still returns a
  `MappedActorType` it logs `BUG: Rule '{}' returned MappedActorType` and retries the
  cache once, then gives up and returns whatever it has.

**Contracts a caller can violate**

- `EntityType` reaching these methods is expected, not an error — every branch checks
  `instanceof EntityType` first. New callers must preserve that ordering, or an entity
  takes the mapped-transfer-object branch and gets the wrong PSM element.
- `getPSMTransferObjectTypeEquivalent` may return `null` or a wrong-typed element when the
  pollution recovery fails; it only logs. Callers that require a non-null result must check.
- The predicates are `@Cached` per source element, so mutating a `TransferObjectType`'s
  mapping or attributes mid-transformation does not invalidate an already-computed answer.
