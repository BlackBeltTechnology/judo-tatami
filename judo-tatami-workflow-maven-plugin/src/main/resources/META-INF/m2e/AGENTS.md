# AGENTS.md — `META-INF/m2e`

Eclipse m2e integration descriptor shipped inside the workflow plugin jar.

| File | Purpose |
|---|---|
| `lifecycle-mapping-metadata.xml` | Tells Eclipse m2e how to schedule this plugin's goals in the IDE. `<pluginExecutionFilter>` matches goals `psm-default-workflow`, `esm-default-workflow`, `default-workflow`; the `<action><execute>` sets `runOnIncremental=false`, `runOnConfiguration=true`, so the full pipeline runs on project configure/update but never on every incremental save. A goal added to the mojo package and not listed here gets no m2e mapping and makes the IDE report an unmapped lifecycle error. |
