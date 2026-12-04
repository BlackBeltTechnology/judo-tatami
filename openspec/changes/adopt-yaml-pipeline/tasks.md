## Tasks for judo-tatami

Part of feature: **adopt-yaml-pipeline**

# Module tasks — judo-tatami (feature adopt-yaml-pipeline, branch feature/JNG-6460_AdoptYamlPipeline)

Source: master design D11 (item 4), test-plan TP-38. Jira JNG-6461. Role: carry the fixed judo-meta-expression-asm (and judo-meta-esm) into the legacy `judo-tatami-workflow-maven-plugin` (the `usePipeline=false` path). Pin bump + regression test; no logic change.

## 1. judo-tatami (rank 9)

- [ ] 1.1 Test first: write TP-38 on the current pins and confirm it fails (more than one measure content adapter after a parallel run).
- [ ] 1.2 Root `pom.xml`: set `judo-meta-expression-asm-version` (and `judo-meta-esm-version`) to the feature CI versions given in the agent prompt; confirm with `mvn dependency:tree` on `judo-tatami-workflow-maven-plugin` that the plugin resolves them.

## F. Folded test tasks (test-plan.md, automated rows)

- [ ] Add unit test: ST legacy workflow single adapter — in judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow; copy harness glue from
      runtime/judo-tatami/judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow/EsmDefaultWorkflowTest.java (parallel run on Northwind); Triple: the legacy workflow, parallel, on Northwind / run / the measure ResourceSet has exactly one content adapter after the run (today up to 4)
      (test-plan #TP-38)

