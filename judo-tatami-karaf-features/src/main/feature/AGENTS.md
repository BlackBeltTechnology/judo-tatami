# AGENTS.md — `judo-tatami-karaf-features/src/main/feature`

Apache Karaf feature descriptor packaging judo-tatami meta, engine, transformation, validation, and workflow OSGi bundles.

| File | Purpose |
| --- | --- |
| `feature.xml` | Declares Karaf feature repositories and bundle sets for `judo-tatami-meta-asm`, `judo-tatami-meta-esm`, `judo-tatami-core`, `judo-tatami-esm2psm`, validation suites, and script-to-operation adapters. Configures transitive feature dependencies on `epsilon-runtime`, `osgi-utils`, and `guava-30` alongside required Zeta bundle versions. |
