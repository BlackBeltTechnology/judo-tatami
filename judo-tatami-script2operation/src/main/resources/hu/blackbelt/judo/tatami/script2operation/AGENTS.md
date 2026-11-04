# AGENTS.md — `judo-tatami-script2operation/src/main/resources/hu/blackbelt/judo/tatami/script2operation`

Maven POM template resources used when assembling standalone operation bundles from generated script classes.

| File | Purpose |
| --- | --- |
| `pom.xml.template` | Archetype Maven project descriptor for generated operation bundles. Injects Maven compiler source/target Java 11 properties and compile-scoped dependency on `hu.blackbelt.judo:judo-operation-utils` using placeholders `ARTIFACT_ID` and `VERSION`. |
