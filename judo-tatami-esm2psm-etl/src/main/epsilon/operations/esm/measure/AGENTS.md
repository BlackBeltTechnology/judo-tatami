# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/operations/esm/measure`

Equivalent-resolution operations for the ESM measure model: measures, units and
duration units to their JUDOPSM counterparts.

| File | Purpose |
|---|---|
| `_importMeasure.eol` | Entry import of the measure operation library; imports `measure.eol` only. `esm/_importAll.eol` loads this file, so a further measure operation file must be listed here to be visible. |
| `measure.eol` | Maps measure-model elements to PSM by ETL rule name. Exports `@cached` `ESM!Measure.getPSMEquivalent()` — picks `CreateDerivedMeasure` when `terms` is non-empty, otherwise `CreateMeasure` — plus `ESM!Unit.getPSMEquivalent()` → `CreateUnit` and `ESM!DurationUnit.getPSMEquivalent()` → `CreateDurationUnit`. Returns undefined when the named rule has not run. |
