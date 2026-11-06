# `referenceTypedElement.etl`

Relation side of entity members. `@lazy @greedy CreateCardinalityForReferenceTypedElement` builds the shared `JUDOPSM!Cardinality` (`lower`/`upper`) every relation rule in the transformation pulls by `equivalent(...)`.
`CreateContainment` (`OneWayRelationMember`, guard `STORED and isComposition()`) → `JUDOPSM!Containment`; `CreateAssociationEndWithoutPartner` (same source, guard `STORED and not isComposition()`) and `CreateAssociationEndWithPartner` (`TwoWayRelationMember`, sets `partner`) → `JUDOPSM!AssociationEnd`, both carrying `reverseCascadeDelete`.
Each appends itself to `s.eContainer.getPSMEquivalent()` relations and sets `target` from the target's PSM equivalent. The one-way guards are mutually exclusive; the two-way rule is unguarded.