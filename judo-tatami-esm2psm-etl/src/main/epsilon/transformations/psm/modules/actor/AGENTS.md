# AGENTS.md — esm2psm ETL actor module

| File | Purpose |
|---|---|
| `actorType.etl` | Transforms `ESM!ActorType`, `ESM!Claim` and `ESM!Access` into PSM actor types, claim transfer attributes, `_MetadataFor…` / `_MetadataSecurityFor…` unmapped types and access relations; concrete actor rules split on principal state (absent / unmapped / mapped) and every rule is guarded by `generateActors`. → see `actorType.etl.AGENTS.md` |
