# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/operations/esm/type`

Equivalent-resolution operations for ESM primitive and custom data types.

| File | Purpose |
|---|---|
| `_importType.eol` | Entry import of the type operation library; imports `type.eol` only. `esm/_importAll.eol` loads this file, so a new type operation file must be listed here to be visible. |
| `type.eol` | One `@cached getPSMEquivalent()` overload per ESM data type, each a flat `self.equivalent("Create<Type>")` lookup; no branching, one-to-one mirror. → see `type.eol.AGENTS.md` |
