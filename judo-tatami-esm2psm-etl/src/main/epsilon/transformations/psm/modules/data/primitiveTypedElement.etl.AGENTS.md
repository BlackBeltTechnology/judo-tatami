# `primitiveTypedElement.etl`

Attribute side of entity members. `@abstract CreatePrimitiveTypedElement` (`ESM!PrimitiveTypedElement` → `JUDOPSM!PrimitiveTypedElement`, extends `CreateNamedElement`) copies `required` and maps `dataType` via `getPSMEquivalent()`.
`CreateAttribute` (`ESM!DataMember` → `JUDOPSM!Attribute`) extends it, guard `memberType == ESM!MemberType#STORED`, id `(esm/<id>)/Attribute`, copies `identifier` and appends to the container's PSM `attributes`.
Derived/transient members are produced elsewhere.