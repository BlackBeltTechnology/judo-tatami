# AGENTS.md — `judo-tatami-karaf-features/src/main/feature`

Apache Karaf feature descriptor packaging judo-tatami meta, engine, transformation, validation, and workflow OSGi bundles.

| File | Purpose |
| --- | --- |
| `feature.xml` | Karaf features for meta, core, transformation, validation, script-to-operation bundles. Core/meta features Epsilon-free, incl. `judo-tatami-meta-script-asm`. Separate `-etl` add-on features + umbrella `judo-tatami-etl`; `pom.xml` verify list covers them. → see `feature.xml.AGENTS.md` See change: split-etl-artifacts. Features `judo-tatami-meta-query`, `judo-tatami-asm2query`; `judo-tatami-workflow` requires the latter. See change: persisted-query-model. |
