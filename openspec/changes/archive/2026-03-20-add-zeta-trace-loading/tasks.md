## 1. Tests First (TDD)

- [x] 1.1 Write test for JSON (Zeta) trace loading via `fromModelsAndTrace()` — assert `isZetaTrace()==true` and `getTransformationTrace()` returns populated map
- [x] 1.2 Write test for XMI (ETL) trace loading via `fromModelsAndTrace()` — assert `isZetaTrace()==false` and `getTransformationTrace()` returns populated map (existing behavior)
- [x] 1.3 Write test for empty stream loading — assert both trace fields are null, `getTransformationTrace()` returns empty map
- [x] 1.4 Write test for Zeta trace save — assert `save()` outputs JSON when `isZetaTrace()==true`
- [x] 1.5 Write test for ETL trace save — assert `save()` outputs XMI when `isZetaTrace()==false` (existing behavior)
- [x] 1.6 Write test for JSON save-load round-trip — save Zeta trace, load it back, verify same mappings
- [x] 1.7 Verify all new tests fail (red phase)

## 2. Update Esm2PsmTransformationTrace

- [x] 2.1 Add `zetaTrace` field (`hu.blackbelt.judo.zeta.transformation.core.TransformationTrace`), remove `@NonNull` from `trace` field
- [x] 2.2 Add `isZetaTrace()` and `getZetaTrace()` methods
- [x] 2.3 Add `rebuildZetaTrace(List<TraceEntry>)` private static helper
- [x] 2.4 Update `fromModelsAndTrace(InputStream)` with format detection: peek byte → JSON branch (ZetaTraceLoader + rebuildZetaTrace), empty branch, XMI branch
- [x] 2.5 Update `getTransformationTrace()` to handle: ETL trace → Zeta trace (convert via cache entries) → empty map
- [x] 2.6 Update `save(OutputStream)` to output JSON when Zeta, XMI when ETL
- [x] 2.7 Verify tests from group 1 pass (green phase)

## 3. Wire Zeta Trace in Esm2PsmZeta

- [x] 3.1 Extract `TransformationTrace` from `TransformationContext` after transformation completes in `Esm2PsmZeta.execute()`
- [x] 3.2 Set `zetaTrace` on the builder when `createTrace=true`, keep empty trace when `false`
- [x] 3.3 Write/update test verifying `Esm2PsmZeta.execute()` with `createTrace=true` produces non-empty Zeta trace

## 4. Verify

- [x] 4.1 Run full `judo-tatami-esm2psm` test suite — all existing tests pass
- [x] 4.2 Run build for the module: `./mvnw clean install -pl judo-tatami-esm2psm`
