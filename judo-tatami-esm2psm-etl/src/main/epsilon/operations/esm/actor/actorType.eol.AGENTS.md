# `actorType.eol`

Maps ESM actor elements to PSM equivalents by rule name.
Exports `@cached` `ESM!ActorType.getPSMEquivalent()` → `CreateActorType` / `CreateMappedActorType` / `CreateActorTypeWithoutPrincipal` depending on whether `principal` is defined and mapped.
`ESM!Access.getPSMTransferObjectRelationEquivalent()` branches on `accessType == DERIVED`.
`ESM!Access.getPSMTransferObjectRelationBindingEquivalent()` chooses navigation-property vs static-navigation binding from the containing actor's principal.
Rule names must match the ETL module or `equivalent` yields undefined.