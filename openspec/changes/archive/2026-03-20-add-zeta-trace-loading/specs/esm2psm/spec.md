## MODIFIED Requirements

### Requirement: Transformation trace creation

The system SHALL optionally produce a transformation trace mapping ESM elements to PSM elements. The trace format depends on the transformation mode: Zeta produces JSON-format traces, ETL produces XMI-format traces.

#### Scenario: Trace creation enabled
- **GIVEN** `createTrace` is set to `true` in `Esm2PsmParameter`
- **WHEN** transformation completes successfully
- **THEN** an `Esm2PsmTransformationTrace` is produced and stored in the `TransformationContext`

#### Scenario: Trace serialization (ETL)
- **GIVEN** a completed `Esm2PsmTransformationTrace` produced by ETL transformation
- **WHEN** `save(OutputStream)` is called
- **THEN** the trace is serialized as XMI to the output stream and can be restored via `fromModelsAndTrace()`

#### Scenario: Trace serialization (Zeta)
- **GIVEN** a completed `Esm2PsmTransformationTrace` produced by Zeta transformation
- **WHEN** `save(OutputStream)` is called
- **THEN** the trace is serialized as JSON to the output stream and can be restored via `fromModelsAndTrace()`
