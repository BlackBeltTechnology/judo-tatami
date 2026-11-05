# `type.eol`

One `@cached getPSMEquivalent()` overload per ESM data type, each a flat `self.equivalent("Create<Type>")` lookup: `XMLType`, `CustomType`, `PasswordType`, `StringType`, `NumericType`, `BooleanType`, `DateType`, `TimestampType`, `TimeType`, `EnumerationType`, `MeasuredType`, `BinaryType`.
No branching — the returned PSM type mirrors the ESM type one-to-one.
Adding an ESM data type requires an overload here plus the matching ETL rule, or resolution yields undefined.