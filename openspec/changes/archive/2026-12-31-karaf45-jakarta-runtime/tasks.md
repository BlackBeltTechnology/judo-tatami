## Tasks for judo-tatami

Part of feature: **karaf45-jakarta-runtime**

# judo-tatami (rank 9)

Change `karaf45-jakarta-runtime`. Build and test on JDK 21.

The script alone is not enough here. Keep the other `javax` packages.

- [x] Run `python openspec/changes/karaf45-jakarta-runtime/convert-jakarta.py <module>` from the superproject, in a commit of its own (design D2, D3). Script run; the orchestrator makes the commits
- [x] The features do not resolve: `cxf-jackson` of the CXF 4 feature file needs `jackson-jakarta-rs` from `karaf-features`. Remove the CXF features where they are not used. `cxf-jackson` removed from `judo-tatami-core` and `judo-tatami-meta-keycloak`: no installed bundle imports a CXF or JAX-RS package
- [x] Existing Pax Exam test passes on Karaf 4.5.1 (test-plan #TP-6)
- [x] Set `<revision>` in `pom.xml` from 1.1.0 to 2.0.0, keep a `-SNAPSHOT` suffix if there is one (design D5)
- [x] Take the CXF features from `apache-cxf-features` of `karaf-features` instead of `org.apache.cxf.karaf` (design D10). Does not apply: no CXF feature is used any more, so the CXF repository, dependency and `cxf-version` are removed
- [x] The module build passes, with the command from the agent prompt

