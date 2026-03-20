## Context

`Esm2PsmTransformationTrace` currently only handles XMI-format traces (ETL). The Zeta transformation (`Esm2PsmZeta`) produces an empty trace map with a TODO comment. Meanwhile, all four tatami-base modules (`Psm2Asm`, `Asm2Rdbms`, `Asm2Keycloak`, `Psm2Measure`) already implement dual-format trace handling using an identical pattern: format detection via byte peeking, `ZetaTraceLoader` for JSON, and `rebuildZetaTrace()` to reconstruct the `ElementResolutionCache`.

## Goals / Non-Goals

**Goals:**
- `Esm2PsmTransformationTrace` supports loading and saving both JSON (Zeta) and XMI (ETL) trace formats
- Format is auto-detected on load — no caller changes needed
- `Esm2PsmZeta.execute()` produces a real Zeta `TransformationTrace` from `TransformationContext`
- Full backward compatibility — existing ETL trace round-trips work unchanged

**Non-Goals:**
- Not modifying `judo-tatami-core` or `ZetaTraceLoader`
- Not modifying the Zeta transformation framework itself
- Not adding trace support to validation modules (`EsmValidationZeta`, `ExpressionValidationOnEsmZeta`)

## Decisions

### 1. Reuse the proven tatami-base pattern exactly

**Decision:** Copy the same structure used in `Psm2AsmTransformationTrace` — dual nullable fields (`trace` + `zetaTrace`), byte-peeking format detection, `rebuildZetaTrace()` helper.

**Rationale:** This pattern is battle-tested across 4 modules. Consistency makes maintenance easier and reduces risk. No reason to innovate here.

**Alternative considered:** Abstract a shared base class for all `*TransformationTrace` classes. Rejected — the classes live in different repos and modules; the duplication is manageable and changes are infrequent.

### 2. Extract Zeta trace from TransformationContext

**Decision:** After `Esm2PsmZeta.execute()` completes, extract the `TransformationTrace` from `TransformationContext.getTransformationTrace()` and set it as `zetaTrace` on the builder (when `createTrace=true`).

**Rationale:** The `TransformationContext` already accumulates all element mappings via `ElementResolutionCache` during transformation. We just need to expose it.

### 3. TDD approach

**Decision:** Write tests first that define the expected trace loading/saving behavior, verify they fail, then implement.

**Rationale:** User requested TDD. Tests will cover: JSON load, XMI load, empty stream, save round-trip for both formats, `isZetaTrace()` checks.

## Risks / Trade-offs

- **[Risk] `TransformationContext.getTransformationTrace()` API may not exist** → Investigate the Zeta framework API; if needed, build trace from `ElementResolutionCache` directly (same as `rebuildZetaTrace()` but from live cache)
- **[Risk] `@NonNull` removal on `trace` field could surface NPEs in callers** → `getTransformationTrace()` handles null by returning empty map; `save()` checks `isZetaTrace()` first. Callers use the method, not the field directly.
