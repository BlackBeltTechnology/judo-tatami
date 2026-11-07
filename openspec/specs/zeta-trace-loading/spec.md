# zeta-trace-loading Specification

## Purpose
TBD - created by archiving change add-zeta-trace-loading. Update Purpose after archive.
## Requirements
### Requirement: Dual-format trace loading

`Esm2PsmTransformationTrace.fromModelsAndTrace()` SHALL auto-detect trace format by peeking at the first non-whitespace byte of the input stream.

#### Scenario: Load JSON (Zeta) trace
- **WHEN** `fromModelsAndTrace()` is called with an InputStream whose first non-whitespace byte is `{`
- **THEN** the trace is parsed as JSON using `ZetaTraceLoader`, element IDs are resolved against the ESM and PSM ResourceSets, `isZetaTrace()` returns `true`, and `getTransformationTrace()` returns a populated `Map<EObject, List<EObject>>`

#### Scenario: Load XMI (ETL) trace
- **WHEN** `fromModelsAndTrace()` is called with an InputStream containing XMI content (first non-whitespace byte is `<`)
- **THEN** the trace is loaded as XMI using the existing ETL mechanism, `isZetaTrace()` returns `false`, and `getTransformationTrace()` returns a populated `Map<EObject, List<EObject>>`

#### Scenario: Load empty stream
- **WHEN** `fromModelsAndTrace()` is called with an empty InputStream (first byte is `-1`)
- **THEN** an `Esm2PsmTransformationTrace` is returned with both `trace` and `zetaTrace` null, `isZetaTrace()` returns `false`, and `getTransformationTrace()` returns an empty map

### Requirement: Dual-format trace saving

`Esm2PsmTransformationTrace.save()` SHALL write the trace in the format matching how it was created.

#### Scenario: Save Zeta trace as JSON
- **WHEN** `save(OutputStream)` is called on a trace where `isZetaTrace()` is `true`
- **THEN** the trace is written as JSON via `zetaTrace.saveToJson()` and `save()` returns `null`

#### Scenario: Save ETL trace as XMI
- **WHEN** `save(OutputStream)` is called on a trace where `isZetaTrace()` is `false` and `trace` is non-null
- **THEN** the trace is written as XMI and `save()` returns the trace `Resource`

### Requirement: Zeta trace round-trip

A Zeta trace saved as JSON SHALL be loadable back into an equivalent `Esm2PsmTransformationTrace`.

#### Scenario: JSON save-load round-trip
- **WHEN** a Zeta-produced `Esm2PsmTransformationTrace` is saved to a byte array and loaded back via `fromModelsAndTrace()`
- **THEN** the loaded trace has `isZetaTrace() == true` and `getTransformationTrace()` returns the same source-to-target mappings as the original

### Requirement: Zeta trace production from transformation

`Esm2PsmZeta.execute()` SHALL produce a real Zeta `TransformationTrace` when `createTrace` is `true`.

#### Scenario: Zeta transformation with trace enabled
- **WHEN** `Esm2PsmZeta.execute()` completes with `createTrace=true`
- **THEN** the returned `Esm2PsmTransformationTrace` has `isZetaTrace() == true` and `getTransformationTrace()` contains entries mapping ESM source elements to PSM target elements

#### Scenario: Zeta transformation with trace disabled
- **WHEN** `Esm2PsmZeta.execute()` completes with `createTrace=false`
- **THEN** the returned `Esm2PsmTransformationTrace` has an empty `getTransformationTrace()`

