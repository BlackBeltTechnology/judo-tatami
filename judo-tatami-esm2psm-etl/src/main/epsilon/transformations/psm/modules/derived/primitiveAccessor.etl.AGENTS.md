# `primitiveAccessor.etl`

Transforms derived ESM data members and static data into JUDOPSM `DataProperty` and `StaticData` elements with getter expressions. Exports rules `CreateDataProperty`, `CreateStaticData`, `CreateStaticDataForTransferAttributeDefaultValue`, `CreateDataPropertyForTransferAttributeDefaultValue`, `CreateDataPropertyForTransferAttributeBinding`, and `CreateStaticDataForTransferAttributeBinding`.
Extends `CreatePrimitiveTypedElement`; requires entity or transfer object container with default/getter expression support.