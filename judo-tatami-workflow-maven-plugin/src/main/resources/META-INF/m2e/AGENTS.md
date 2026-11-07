# AGENTS.md — `META-INF/m2e`

Eclipse m2e integration descriptor shipped inside the workflow plugin jar.

| File | Purpose |
|---|---|
| `lifecycle-mapping-metadata.xml` | Tells Eclipse m2e how to schedule this plugin's goals in the IDE; `<pluginExecutionFilter>` matches pipeline goals, `<action><execute>` sets `runOnIncremental=false`. → see `lifecycle-mapping-metadata.xml.AGENTS.md` |
