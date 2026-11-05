## Why

`Esm2PsmTransformationTrace` only supports ETL's XMI trace format. All four transformation traces in tatami-base (`Psm2Asm`, `Asm2Rdbms`, `Asm2Keycloak`, `Psm2Measure`) already support dual-format trace loading (JSON for Zeta, XMI for ETL) with automatic format detection. The ESM2PSM module needs the same capability so the full pipeline can round-trip Zeta traces end-to-end.

## What Changes

- Add `zetaTrace` field to `Esm2PsmTransformationTrace` for storing Zeta transformation traces
- Make the `trace` field nullable (remove `@NonNull`) to allow either ETL or Zeta trace
- Add format detection in `fromModelsAndTrace()` — peek first byte to choose JSON (Zeta) vs XMI (ETL) vs empty
- Add `isZetaTrace()`, `getZetaTrace()`, `rebuildZetaTrace()` helper methods
- Update `getTransformationTrace()` to fall through: ETL → Zeta (convert to legacy map) → empty
- Update `save()` to output JSON when Zeta trace, XMI when ETL trace
- Wire `Esm2PsmZeta.execute()` to extract and store the Zeta `TransformationTrace` from `TransformationContext`

## Capabilities

### New Capabilities
- `zeta-trace-loading`: Dual-format trace loading/saving for `Esm2PsmTransformationTrace` — auto-detect JSON (Zeta) vs XMI (ETL) format on load, save in the matching format

### Modified Capabilities
- `esm2psm`: Trace serialization requirement now supports both JSON and XMI formats; `Esm2PsmZeta` produces a real Zeta trace instead of an empty map

## Impact

- **Files:** `Esm2PsmTransformationTrace.java`, `Esm2PsmZeta.java`
- **Dependencies:** Uses `ZetaTraceLoader`, `TraceEntry` from `judo-tatami-core` (already a dependency), `ElementResolutionCache` from `judo-zeta-transformation-core` (already a dependency)
- **API:** `Esm2PsmTransformationTrace` gains new methods (`isZetaTrace()`, `getZetaTrace()`). Existing API is backward-compatible — `getTransformationTrace()` still returns `Map<EObject, List<EObject>>` for both modes.
- **No breaking changes** — ETL trace loading continues to work unchanged
