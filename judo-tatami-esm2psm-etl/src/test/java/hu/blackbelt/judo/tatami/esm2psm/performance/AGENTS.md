# AGENTS.md — `judo-tatami-esm2psm-etl/src/test/java/hu/blackbelt/judo/tatami/esm2psm/performance`

Synthetic domain model generators for transformation performance benchmarking.

| File | Purpose |
| --- | --- |
| `RealisticModelGenerator.java` | Programmatic generator creating production-scale synthetic ESM models modelled after RackInspect metrics for performance tests. Exports `scaled(double)`, `generate()`, `getModelStatistics()`, `getDefaultStatistics()`. Generates self-contained ESM model hierarchies with proportional entities, relations, operations, and packages without external file dependencies. |
