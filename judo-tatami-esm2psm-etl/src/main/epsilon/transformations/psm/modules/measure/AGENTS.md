# AGENTS.md — esm2psm ETL measure module

| File | Purpose |
|---|---|
| `measure.etl` | Maps ESM measures to PSM. Rules `CreateMeasure` / `CreateDerivedMeasure` split on guard `s.terms.isEmpty()`; plus `CreateUnit`, `CreateDurationUnit` (`ESM!DurationType`→`JUDOPSM!DurationType`), `CreateMeasureDefinitionTerm`, `CreateMeasuredType`. Each rule stamps `t.setId("(esm/"+s.getId()+")/<Type>")`; units and terms append to `s.eContainer.getPSMEquivalent()`, so container must transform first. |
