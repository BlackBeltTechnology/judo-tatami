# AGENTS.md — `judo-tatami-esm2psm/src/main/epsilon/operations/esm/actor`

Equivalent-resolution operations for ESM actors: picks which ETL rule produced
the PSM counterpart of an `ActorType` or one of its `Access` members.

| File | Purpose |
|---|---|
| `_importActor.eol` | Entry import of the actor operation library; imports `actorType.eol` only. `esm/_importAll.eol` loads this file, so a new actor operation file must be added here to be visible. |
| `actorType.eol` | Maps ESM actor elements to their PSM equivalents by rule name. Exports `@cached` `ESM!ActorType.getPSMEquivalent()` → `CreateActorType` / `CreateMappedActorType` / `CreateActorTypeWithoutPrincipal` depending on whether `principal` is defined and mapped; `ESM!Access.getPSMTransferObjectRelationEquivalent()` branching on `accessType == DERIVED`; and `ESM!Access.getPSMTransferObjectRelationBindingEquivalent()` choosing navigation-property vs static-navigation binding from the containing actor's principal. Rule names must match the ETL module or `equivalent` yields undefined. |
