## Why

This change is part of the multi-module feature: **adopt-yaml-pipeline**

### Master Feature Context
> Master change for feature `adopt-yaml-pipeline` (JNG-6460, branch `feature/JNG-6460_AdoptYamlPipeline`).
> Module change: `template/judo-esm-fullstack-project-template/openspec/changes/adopt-yaml-pipeline/`
> (template-local capability deltas).

## Why

Generated projects still build their models with the per-module `judo-tatami-workflow` /
`judo-tatami-client-workflow` plugins and run each code generator as a separate `generate` execution in
its module pom. RackInspect (develop `c7e8f227`, "Zeta update", #259) moved all of this into a single
`judo-pipeline-maven-plugin:execute` run driven by `application/model/pipeline.yaml`. Its full build
dropped from about 2:20 to about 1:47. To get there it hand-edited 10 template-generated poms and listed
them in `.generator-ignore`. Every other project would have to repeat that by hand, and RackInspect's
copies will drift from the template.

The upstream blockers are fixed on judo-ng develop:
- JNG-6445: models saved, PSM false positive fixed.
- JNG-6450 / JNG-6451: the UI model is saved and the model version placeholder replaced.
- JNG-6452: generators run inside the pipeline.
- JNG-6454: build performance.
- JNG-6446: the Karaf startup schema check runs without Epsilon.

`versions` develop pins `judo-tatami-pipeline-version` `890915fa` and `judo-zeta-version` `19e56314`. The
template can now emit the pipeline layout itself.

## What Changes

- New generation flag `usePipeline`, **default `true`**; it applies only when the model module is generated.
  `false` emits the current workflow-plugin layout byte for byte, as an escape hatch.
- New template `model/pipeline.yaml.hbs`:
  - all transformation stages on engine `ZETA`, with `asm2rdbms` dialects rendered from the `sqlDialects`
    generation parameter and the `rdbms*` properties;
  - validation bound to `validateModels`;
  - one generator entry per former `generate` execution: `psm-sdk`, `psm-internal`, `psm-rest`, `psm-app`,
    and per actor `ui-react`, `ui-typescript-rest`, `ui-e2e`;
  - each generator keeps its old target directory, so the existing `.generator-ignore` and
    `.generated-files-*` stay valid.
- `model/pom.xml.hbs`, when `usePipeline`:
  - `judo-pipeline-maven-plugin:execute` with `config` = `pipeline.yaml` replaces
    `judo-tatami-workflow-maven-plugin:default-workflow`;
  - `pipeline.validateModels` / `pipeline.validateChecksum` alias properties, so `-DvalidateModels=false` and
    `-DvalidateChecksum=false` still reach the plugin;
  - the node and pnpm properties the UI generators need;
  - the backend model bundle excludes `*-ui.*`.
- `frontend-react/model/pom.xml.hbs` and `e2e/model/pom.xml.hbs`, when `usePipeline`:
  - `judo-tatami-client-workflow` is removed;
  - `maven-resources-plugin:copy-resources` copies `<model>-ui.model` / `<model>-ui.json` from the model
    module's output;
  - a `provided` dependency on `<artifactId>-application-model` orders the reactor.
- `sdk`, `internal`, `rest`, `app`, `frontend-react/actor` and `e2e/actor` pom templates, when `usePipeline`:
  - the `generate` executions and their generator-only plugin dependencies are not emitted;
  - `checksum`, `resetChecksum` and `synchronizeGitignore` stay.
- Root `pom.xml.hbs`: the m2e lifecycle mapping for `judo-pipeline-maven-plugin:execute` replaces the two
  workflow-plugin mappings when `usePipeline`.
- `judo.sh.hbs`: the frontend-only build installs `application/model` first, because the UI model now comes
  from there.
- Version wiring:
  - new `judoTatamiPipelineVersion` template parameter;
  - a `<judo-tatami-pipeline-version>` line in `pom.xml.judo-properties-definition.fragment.hbs`;
  - a pin in the template's own pom and the template-test generator configuration.
- Files the pipeline requires: in pipeline mode the template emits `frontend-react/generator-overrides/ui-react/`
  and `ui-typescript/` (with a `gitkeep` placeholder) and a per-actor `generator-parameter.properties`. The
  pipeline fails on a missing template URI or parameter file; the old plugin only warned.
- Build switches: generator `enabled:` aliases map the existing `-DskipGenerateFrontendReact`,
  `-DskipGenerateServices` and `-DskipGenerateE2E` switches and the `judo.sh` frontend-only, `-a` and `-M`
  modes onto the single pipeline run.
- Customisation: every `pipeline.yaml` generator entry is its own overridable fragment (plus an extra-generators
  fragment), and the pipeline-mode model pom gets properties/plugins/profiles fragments, so customisations no
  longer need `.generator-ignore`.
- **BREAKING** for existing generated projects that hand-edited any of the poms above or protected them in
  `.generator-ignore`. Their regenerate output changes shape. Migration: drop **all** affected entries from
  `.generator-ignore` together (partial protection leaves a build that generates nothing) and regenerate;
  re-apply genuine customisations through template fragments. `usePipeline=false` keeps the old layout.

Out of scope, stays project-specific: RackInspect's scheduler `osgi-liquibase` swap, its test-pom query-model
settings, the removal of its ai_service frontend module, its Karaf `epsilon-runtime` fragment, and its guice
generation on psm-internal (its own #38; it moves into an overridden generator fragment on migration).

### Scope expansion (re-plan 2026-12-04, after SHIP_IT_BLOCKED at stop-gate M1.0)

Making the template-test invoker really build generated Northwind (task 1.0) exposed a pre-existing **esm2ui**
defect in judo-tatami-client, present in both the ETL and the Zeta engine. The JNG-6004 "recursive outputs" rule
makes an operation's input-form call action on an (inherited) output page target **that output page itself**.
The rule was meant only for parameterless re-runs. judo-ui-react then emits a call to an opener that does not
exist (TS2552) for Northwind actors `internal_user` and `auth_internal_user`.

Diagnosis spike: `.orchestra/features/adopt-yaml-pipeline/spike-root-cause.md`. User decisions 2026-12-04:
expand the scope; after the spike, the corrected scope below (it replaces the first proposal to change
judo-ui-react-template). The feature therefore also:
- fixes the rule in **judo-tatami-client** (rank 8) in ETL and Zeta together: self-target only operations without
  input. This is one guard per engine, with an ETL+Zeta dual regression test on Northwind. Blast radius: 2
  Northwind actions; 0 changes in the judo-tatami-tests models and RackInspect.
- rebuilds **judo-tatami-pipeline** (rank 10) against the fixed judo-tatami-client, because pipeline-mode projects
  run esm2ui inside `judo-pipeline-maven-plugin`;
- routes the feature versions into the template-test and judo-tatami-tests generation (master D10).

judo-ui-react-template is **not** changed.

### Scope expansion 2 (re-plan 2026-12-04, after SHIP_IT_BLOCKED at the integrated build)

The integrated scoped build exposed **JNG-6461**. A design spike with measured reproduction
(`.orchestra/features/adopt-yaml-pipeline/spike-threadsafety-design.md`) found two races of the form "an adapter is
installed while another thread reads":
- on the **measure ResourceSet** during the parallel ASM phase, in both the YAML pipeline and today's legacy workflow
  (18 % failure and 8 % silent corruption with 2 threads);
- on the **ESM ResourceSet** during YAML phase 2, through `EsmModelCache` install and re-install.

With `usePipeline=true` as the default, the template-test and every generated build are exposed. User decision:
do the full fix inside this feature. Added modules:
- **judo-meta-esm** (rank 4): idempotent `EsmModelCache` adapter registration;
- **judo-meta-expression-asm** (rank 6): one `MeasureChangeDispatcher` per ResourceSet;
- **judo-tatami** (rank 9): pins the fixed expression-asm for the legacy workflow plugin (the `usePipeline=false`
  path).

judo-tatami-pipeline additionally pre-warms the ESM cache single-threaded and pins both fixed versions. The
template and judo-tatami-tests pick up the new feature builds.

## Capabilities

### New Capabilities
- `model-build-pipeline`: How a generated project builds its models and runs its code generators. One YAML
  pipeline run in the model module, its generator targets, the UI model hand-off to frontend-react and e2e,
  and the `usePipeline=false` fallback.

- `expression-measure-adapter-concurrency`: one measure-change adapter and one ESM cache adapter per ResourceSet,
  installed race-free, so the parallel workflows cannot corrupt shared models. Added by scope expansion 2.
- `esm2ui-operation-call-targets`: an input-form (or input-selector) call action never targets its containing
  output page. The JNG-6004 self-target stays only for operations without input. Added by the 2026-12-04 scope expansion.

### Modified Capabilities
None at the superproject level. The template module's own specs change in the module change
(`template/judo-esm-fullstack-project-template/openspec/changes/adopt-yaml-pipeline/`):
- `template-helpers`: a new `usePipeline` generation flag whose default is `true`, unlike the other optional
  flags.
- `template-resources`: the registry declares `model/pipeline.yaml`, conditional on `usePipeline`; the root
  pom carries the pipeline m2e mapping and `judo-tatami-pipeline-version`.
- `template-test`: the Northwind generated-project build runs through the YAML pipeline by default, and the
  `usePipeline=false` layout still generates.

## Impact

- **Templates** (`judo-esm-fullstack-project-template-application`):
  - `model/pom.xml.hbs`, new `model/pipeline.yaml.hbs`;
  - `frontend-react/model/pom.xml.hbs`, `e2e/model/pom.xml.hbs`;
  - `sdk`, `internal`, `rest`, `app` `pom.xml.hbs`;
  - `frontend-react/actor/pom.xml.hbs`, `e2e/actor/pom.xml.hbs`;
  - `pom.xml.judo-properties-definition.fragment.hbs`;
  - `fullstack-project.yaml` registration.
- **Templates** (`-root`): `pom.xml.hbs` (m2e mapping, version property), `judo.sh.hbs`.
- **judo-tatami-client** (esm2ui, ETL + Zeta): one guard per engine on the JNG-6004 self-target rule + ETL/Zeta
  dual regression test.
- **judo-tatami-pipeline**: `judo-tatami-client-version` bump; plugin test asserts the fixed targets.
- **Helpers** (`-common`): `StoredVariableHelper.USE_PIPELINE` and `shouldUsePipeline()`.
- **Build**: the template pom and `judo-esm-fullstack-project-template-test/pom.xml` get a
  `judo-tatami-pipeline-version` pin and a `judoTatamiPipelineVersion` parameter. The generated project gains
  a dependency on `hu.blackbelt.judo.tatami:judo-pipeline-maven-plugin`.
- **Downstream**:
  - RackInspect can delete its hand-maintained `pipeline.yaml` and 10 `.generator-ignore` pom entries once it
    regenerates on the released template.
  - Other projects pick up the pipeline on their next template bump.
- **Rollback**: set `usePipeline=false` in `generator-parameter.properties` (per project) or revert the
  template version. No runtime or database impact: the model files produced are equal to the workflow
  plugins' output, as RackInspect's old-vs-new comparison showed (DB files equal up to table and foreign-key
  order, UI model equal except the version field).


### Module-Specific Context (judo-tatami)
# judo-tatami — module agent doctrine

## Module purpose

`judo-tatami` is the **front and back ends** of the JUDO model-to-model
transformation chain plus the orchestrator that drives the whole chain. It owns
the two edges the pipeline cannot be assembled without: the *entry* edge, where a
designer-authored ESM (Editor Specific Model) is lowered into the canonical PSM,
and the *exit* edge, where an ASM is lowered into a Script model and that Script
model is compiled into an actually deployable OSGi bundle of operation classes.
Between those two edges sit the PSM→ASM→RDBMS/Keycloak/Expression/Measure steps,
which live in the sibling repository `judo-tatami-base` and are consumed here as
ordinary Maven dependencies.

Its second, equally load-bearing job is orchestration. `judo-tatami-workflow`
declares the *order* in which every step of the estate runs — steps from this
repo and from `judo-tatami-base` alike — sequencing them over a shared
`TransformationContext`, with parallel branches, conditional work, metrics and
per-step tracing. Three delivery shapes wrap that engine: an OSGi service for
Karaf, a Maven plugin for build-time generation, and a Karaf feature descriptor
that installs the entire pipeline into a container.

Position relative to its neighbours:

- **`judo-tatami-core`** (external dependency) is *below* this module: it
  supplies the primitives — `WorkFlowEngine`, `Work`, `WorkFlow`,
  `TransformationContext`, `AbstractTransformationWork` — that every step here
  extends. This repo contains no copy of them.
- **`judo-tatami-base`** (external dependency) is *beside* this module: it holds
  the middle transformation steps (PSM→ASM, PSM→Measure, ASM→RDBMS,
  ASM→Expression, ASM→Keycloak, RDBMS→Liquibase) that `judo-tatami-workflow`
  wires into its default workflows.
- **`judo-tatami-pipeline`** is *above* this module: it is the newer pipeline
  runner that consumes these transformation bundles. `judo-tatami-workflow` here
  is the workflow-engine generation of the same idea and remains the definition
  consumed by the Maven plugin and the Karaf features.

**Repository:** BlackBeltTechnology/judo-tatami ·
**Artifact:** `hu.blackbelt.judo.tatami:judo-tatami-parent` (aggregator POM,
version `1.1.0-SNAPSHOT`) ·
**License:** EPL-2.0 · **Java:** 21 ·
**Build:** Maven 3.9.4 with the bundled wrapper (`./mvnw`).

Core modules are **Epsilon-free** and run the Zeta engine (annotated Java rule
classes under `.../zeta/rules`) by default. The legacy Eclipse Epsilon **EOL/ETL
scripts** live only in `-etl` add-on modules (`judo-tatami-esm2psm-etl` holds
`src/main/epsilon/`); core reaches them through an `*EtlEngine` SPI resolved by
`EtlEngineRegistry` (ServiceLoader, or a DS component in Karaf). A missing
add-on fails fast with `EtlEngineMissingException` naming the artifact.
`judo-tatami-asm2script` and `judo-tatami-script2operation` run no ETL at all
(Java extractor / codegen).

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, which
activates on `skipModules != true` — i.e. it is on by default, but a build that
does not name it explicitly still needs `-P modules` when the property is
otherwise set. Declared build order is the order below.

<modules>
  <module>judo-tatami-esm2psm</module>
  <module>judo-tatami-esm2psm-etl</module>
  <module>judo-tatami-asm2script</module>
  <module>judo-tatami-script2operation</module>
  <module>judo-tatami-esm-validation</module>
  <module>judo-tatami-esm-validation-etl</module>
  <module>judo-tatami-expression-esm-validation</module>
  <module>judo-tatami-expression-esm-validation-etl</module>
  <module>judo-tatami-workflow</module>
  <module>judo-tatami-workflow-osgi</module>
  <module>judo-tatami-workflow-maven-plugin</module>
  <module>judo-tatami-workflow-maven-plugin-docs</module>
  <module>judo-tatami-workflow-maven-plugin-test</module>
  <module>judo-tatami-karaf-features</module>
  <module>judo-tatami-osgi-itest</module>
</modules>

| Reactor module | Packaging | Reads → writes, and what it is for |
|---|---|---|
| `judo-tatami-esm2psm` | `bundle` | **ESM → PSM.** The pipeline's entry step: lowers the designer-facing editor model into the canonical platform model — namespaces, entity types, relations, transfer object types, actors, operations, measures, derived accessors and invariant constraints. Zeta-only core (`Esm2PsmZeta`, `zeta/rules/*Rules`); no Epsilon. Declares the `Esm2PsmEtlEngine` SPI for the ETL path. Emits `Esm2PsmTransformationTrace` mapping every source ESM `EObject` to its PSM counterpart. |
| `judo-tatami-esm2psm-etl` | `bundle` | **ETL add-on of ESM → PSM.** Holds `etl.Esm2Psm` (entry, still dual-mode), `Esm2PsmEtlEngineImpl`, the DS `Esm2PsmEtlEngineComponent`, the Epsilon scripts under `src/main/epsilon/`, and the ETL-vs-Zeta comparison tests. The only place Epsilon enters the ESM→PSM stage. |
| `judo-tatami-asm2script` | `bundle` | **ASM (+ Expression, JQL, Measure) → Script.** Extracts the JCL bodies embedded in an ASM — derived expressions, operation bodies — and materialises them as a typed Script model via the JCL script builders and the ASM/measure expression adapters. This is where declarative model content becomes executable program structure. |
| `judo-tatami-script2operation` | `bundle` | **Script → deployable operation bundle.** The pipeline's exit step, and the only one whose output is not a model: it generates Java operation sources from the Script model, compiles them in-process with the Java Embedded Compiler (JDT/ECJ backends), and packages the classes with TinyBundle into an OSGi bundle handed back as an `InputStream`. `pom.xml.template` under its resources is the POM stamped into that generated artifact. |
| `judo-tatami-esm-validation` | `bundle` | **ESM → diagnostics.** Structural validation of the editor model before any lowering happens, so a malformed ESM fails at the pipeline's front door rather than surfacing as an incomprehensible ASM defect later. `ValidationMode` (`EPSILON`/`ZETA`/`DUAL`) selects the engine; ZETA runs the real Java rules (`EsmValidator`). EVL goes through the `EsmValidationEtlEngine` SPI. The work item reports rather than transforms. |
| `judo-tatami-esm-validation-etl` | `bundle` | **ETL add-on of ESM validation.** `EsmValidationEtlEngineImpl` (EVL body) + DS component; Epsilon only here. |
| `judo-tatami-expression-esm-validation-etl` | `bundle` | **ETL add-on of expression-on-ESM validation.** `ExpressionValidationOnEsmEtlEngineImpl` (EVL body) + DS component; Epsilon only here. |
| `judo-tatami-expression-esm-validation` | `bundle` | **Expression (resolved over ESM) → diagnostics.** Validates the expression bodies written against an editor model. ZETA runs `ExpressionZetaValidator`; EVL goes through the `ExpressionValidationOnEsmEtlEngine` SPI. To do so it runs the real lowering chain — it depends on `esm2psm`, `psm2asm`, `psm2measure` and `asm2expression` — so an expression is checked against the ASM/measure context it will actually be evaluated in, not against a guess. |
| `judo-tatami-workflow` | `bundle` | **The orchestration definition — no model of its own.** Declares which steps run, in what order, and on which shared state: `AbstractTatamiPipelineWorkflow`, `DefaultWorkflow`, `EsmDefaultWorkflow` (starts at ESM), `PsmDefaultWorkflow` (starts at PSM), plus `CheckWork`, `WorkflowHelper`, `DefaultWorkflowSetupParameters`, `DefaultWorkflowSave` and the metrics collectors. Depends on every transformation and validation bundle in both this repo and `judo-tatami-base` — it is the single place the estate's step order is written down. |
| `judo-tatami-workflow-osgi` | `bundle` | **Runtime delivery of the workflow into Karaf.** Registers the workflow as an OSGi component, tracks incoming PSM model services (`PsmWorkflowDefaultPsmModelTracker`), and publishes each produced model back through `TransformationContextRegistrationService` so downstream bundles resolve them as services. Turns a batch pipeline into a container-resident, model-triggered process. |
| `judo-tatami-workflow-maven-plugin` | `maven-plugin` | **Build-time delivery of the same workflow.** Goals `esm-default-workflow`, `psm-default-workflow` and `default-workflow` run the pipeline during a consumer project's build; `DialectParam` selects the RDBMS dialects to generate for. This is how an application project gets generated artifacts without a running Karaf. |
| `judo-tatami-workflow-maven-plugin-docs` | `jar` | **Documentation artifact for the plugin.** Carries no Java: it renders the plugin's AsciiDoc (and the PlantUML diagrams produced by the `generate-github-asciidoc-diagrams` profile) into a publishable jar, so goal/parameter documentation is versioned and released alongside the plugin it describes. |
| `judo-tatami-workflow-maven-plugin-test` | `jar` | **End-to-end proof the plugin works.** Invokes the published goals against the Northwind demo ESM and PSM models and asserts the full artifact set (ASM, measure, RDBMS, Liquibase) comes out. Never installed as a library — it exists to fail the build when a mojo signature or workflow wiring regresses. |
| `judo-tatami-karaf-features` | `feature` | **Container installation descriptor.** `src/main/feature/feature.xml` declares 30+ Karaf features covering the metamodel OSGi bundles, the Epsilon/EMF/Xtext/CXF third-party stacks, and every tatami transformation bundle, so an operator installs the whole pipeline by feature name instead of resolving bundles by hand. Packaging-only — no sources. |
| `judo-tatami-osgi-itest` | `jar` | **Karaf Pax Exam proof of Zeta/ETL mode switch.** Test-only; install/deploy skipped. Boots Karaf 4.4.7 with feature `judo-tatami-psm2asm` (no Epsilon), then installs `judo-tatami-psm2asm-etl` late and flips the ConfigurationAdmin PID `hu.blackbelt.judo.tatami.transformation` ZETA↔ETL. See its `AGENTS.md`. |

## Build commands

Use the bundled Maven wrapper (`./mvnw`), never a repo-root `mvn`.

```sh
# Full build with all modules
./mvnw clean install -P modules

# Run all tests
./mvnw clean test -P modules

# Run a single module
./mvnw clean install -pl judo-tatami-workflow

# Run a single test class
./mvnw test -P modules -pl judo-tatami-esm2psm-etl -Dtest=Esm2PsmTypeTest

# Run a single test method
./mvnw test -P modules -pl judo-tatami-esm2psm-etl -Dtest=Esm2PsmTypeTest#testCreateType

# Skip tests
./mvnw clean install -P modules -DskipTests
```

> **Note:** The `-P modules` profile is required for all multi-module operations.
> Without it, only the parent POM is processed.

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Activates all submodule builds (required for most operations) |
| `generate-checksum` | Generates checksums for artifacts |
| `sign-artifacts` | GPG artifact signing (using simplify4u sign-maven-plugin) |
| `release-dummy` | Test release profile |
| `release-judong` | Deploy to JudoNG Nexus repository |
| `release-central` | Deploy to Maven Central (with Sonatype staging) |
| `generate-github-asciidoc-diagrams` | Generate PlantUML diagrams from AsciiDoc |
| `update-source-code-license` | Update license headers in source files |
| `performance` | Clears the Surefire `excludedGroups` exclusion so the performance-tagged comparison tests run |

## Configuration surface

The root `pom.xml` is the whole build contract: it holds every dependency
version, all plugin configuration, and the profiles above; submodule POMs
declare only their own dependencies. `install_tatami.karaf` is the Karaf shell
script that installs the released features into a container. Test logging is
shared — every module points at the repository-root `logback-test.xml` via
`${maven.multiModuleProjectDirectory}/logback-test.xml`, so a logging change is
made once, at the root, not per module. CI is defined by
`.github/workflows/build.yml` (build, test, deploy, release). The Karaf feature
descriptor is documented in its own directory `AGENTS.md`.

## Technology stack

### Core technologies

- **Eclipse Epsilon** (v2.8.0) — Legacy ETL engine; only in `-etl` add-on modules
- **Apache Karaf** (v4.4.7) — OSGi container for runtime deployment
- **Apache Felix** (`maven-bundle-plugin` v3.5.0) — OSGi bundle packaging
- **Google Guice** (v5.1.0) — Dependency injection
- **Google Guava** (v30.0-jre) — Core utilities
- **Java Embedded Compiler** (v1.1.0) — Runtime Java compilation (JDT and ECJ backends)
- **CXF** (v3.5.6) with **Jackson** (v2.17.2) — REST/JSON support
- **Lombok** (v1.18.34) — Boilerplate reduction

### Metamodel dependencies (`judo-meta-*`)

The metamodel libraries consumed by transformations: `judo-meta-esm` (Editor
Specific Model), `judo-meta-psm` (Platform Specific Model), `judo-meta-asm`
(Architecture Specific Model), `judo-meta-jql` (JUDO Query Language),
`judo-meta-expression` (expression model with ASM/ESM/PSM adapters),
`judo-meta-measure` (measurement model), `judo-meta-rdbms` (relational database
model), `judo-meta-liquibase` (database migration model), `judo-meta-keycloak`
(security/IAM model), `judo-meta-script` (script model) and `judo-meta-jcl`
(JUDO Code Language model).

### External transformation dependencies

- **judo-tatami-core** — Core transformation infrastructure (WorkFlowEngine, Work, WorkFlow, TransformationContext, AbstractTransformationWork)
- **judo-tatami-base** — Additional transformation steps not in this repo (PSM→ASM, ASM→RDBMS, ASM→Expression, ASM→Keycloak, PSM→Measure, RDBMS→Liquibase)
- **judo-tatami-util** — Shared transformation utilities

### Build & quality

- **Maven Surefire** (v3.5.1) — Test runner
- **JUnit 5 Jupiter** (v5.5.1) — Test framework
- **Mockito** (v4.8.0) — Mocking framework
- **Hamcrest** — Assertion matchers
- **JaCoCo** (v0.8.12) — Code coverage
- **SonarQube** (v3.9.1) — Static analysis (on `develop` branch)

## Development environment

**Required:**

- Java 21 JDK (Zulu distribution recommended)
- Maven 3.9.4+ (or use `./mvnw` wrapper)
- Access to JudoNG Nexus repository for dependency resolution

**Logback configuration:** All modules reference a shared `logback-test.xml` at
the repository root via `${maven.multiModuleProjectDirectory}/logback-test.xml`.

## Git workflow

- **Main Branch:** `develop`
- **Versioning:** `1.1.0-SNAPSHOT` (development versions use `major.minor.qualifier.date_commitId_branch` format)
- **Branch naming:** `feature/JNG-NUMBER_short_summary` for features, `bugfix/JNG-NUMBER_short_summary` for fixes
- **Every commit must reference a JIRA ticket** (e.g., `JNG-xxx`)
- **CI:** GitHub Actions on `judong` runner, JDK 21 Zulu, 30-minute timeout
- See [CIFLOW.md](.github/CIFLOW.md) for full CI/CD documentation

## Scope guard — invariants an edit must not break

1. The `-P modules` Maven profile must be active for any multi-module build or test execution.
2. Many transformation steps (PSM→ASM, ASM→RDBMS, etc.) live in the external `judo-tatami-base` dependency, not in this repository. This repo contains ESM→PSM (+ `-etl` add-ons), ASM→Script, Script→Operation, validations (+ `-etl` add-ons), and the workflow orchestration.
3. Epsilon EOL/ETL scripts live only in `-etl` add-on modules (`judo-tatami-esm2psm-etl/src/main/epsilon/`, packaged to `tatami/` in the JAR). Core modules never import `.etl` classes or Epsilon; the dependency points `-etl` → core. When modifying transformations, edit the `.eol`/`.etl` files, not generated Java code.
4. The `TransformationContext` is the central state-sharing mechanism — all Work items read input models from it and write output models back to it.
5. The `Script2Operation` module compiles generated Java code at runtime using the Java Embedded Compiler, producing an OSGi bundle as an `InputStream`.
6. RDBMS transformations support multiple database dialects (HSQLDB, PostgreSQL, Oracle) configured via `dialectList` in `DefaultWorkflowSetupParameters`.
7. Test models are loaded from external resources (`.model` files) — tests are integration-style, running actual transformations against test models.
8. Where a step ships both an Epsilon ETL and a Zeta Java rule set, the two are held to identical output by comparison tests. Changing one engine without the other breaks that equivalence, not just a test.

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Related documentation

- [README.md](README.md) — Project overview with Mermaid diagrams of the pipeline
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development environment and contribution guidelines
- [CI/CD Flow](.github/CIFLOW.md) — Branching strategy and GitHub Actions workflows
- [judo-community](https://github.com/BlackBeltTechnology/judo-community) — Parent aggregator project

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.


## What Changes

Changes specific to `judo-tatami` as part of the adopt-yaml-pipeline feature.
See design.md and tasks.md for implementation details.
