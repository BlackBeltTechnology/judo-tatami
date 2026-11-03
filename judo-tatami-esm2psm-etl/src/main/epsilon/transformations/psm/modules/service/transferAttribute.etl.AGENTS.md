# `transferAttribute.etl`

Builds `JUDOPSM!TransferAttribute` from ESM `DataMember`. Rules split by `s.memberType`: `CreateTransferAttributeFromAttribute` (TRANSIENT), `CreateTransferAttributeFromBound` (MAPPED, binds to `CreateAttribute` or `CreateDataProperty`), `CreateTransferAttributeFromProperty`, `CreateTransferAttributeForDefaultValue`, plus two `...ForDefaultTransferObjectType` variants.
All guard on `generateTransferObjectTypes`.