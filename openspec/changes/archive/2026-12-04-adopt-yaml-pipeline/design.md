## Context

Part of feature: **adopt-yaml-pipeline**

## Module: judo-tatami

### Module Architecture (from AGENTS.md)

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


## Design

## Context

Today the generated project builds models in three places:

```
 application/model           judo-tatami-workflow-maven-plugin:default-workflow   (server models)
 frontend-react/model        judo-tatami-client-workflow-maven-plugin             (esm2ui, again)
 e2e/model                   judo-tatami-client-workflow-maven-plugin             (esm2ui, again)
 sdk|internal|rest|app       judo-*-generator-maven-plugin:generate               (PSM generators)
 frontend-react/<actor>      generate x2 (ui-react, ui-typescript-rest)
 e2e/<actor>                 generate x1 (playwright-e2e)
```

The reference implementation is RackInspect develop `c7e8f227` (#259):

```
 application/model           judo-pipeline-maven-plugin:execute  <- pipeline.yaml
                               stages: esm2psm .. rdbms2liquibase, esm2ui   (engine ZETA, parallel)
                               generators: psm-sdk, psm-internal, psm-rest, psm-app,
                                           ui-react, ui-typescript-rest, ui-e2e
                               targetDirectory = each old destination
 frontend-react/model,       maven-resources-plugin:copy-resources of <model>-ui.{model,json}
 e2e/model                     + provided dep on -application-model (reactor order only)
 module poms                 checksum / resetChecksum / synchronizeGitignore only
```

Measured there: full build about 2:20 down to about 1:47. The model files are equal to the workflow output,
except DB table and foreign-key order and the UI model `version` field. All upstream blockers (JNG-6445,
6446, 6450, 6451, 6452, 6454) are merged on judo-ng develop. `versions` develop pins
`judo-tatami-pipeline-version` `890915fa` (2026-12-03).

Constraints verified on judo-tatami-pipeline `origin/develop`:
- `YamlConfigLoader` expands `${...}` from raw pom properties, then system properties. An undefined key throws
  `ConfigException("Undefined property")`.
- `TemplateUriResolver` fails on a template URI that does not resolve.
- `GeneratorWork` fails on a missing `parameterFiles` entry ("parameter file does not exist").
- Every generated file is checksum-tracked (`.generated-files*`). Projects protect hand edits with
  `.generator-ignore`.

## Goals / Non-Goals

**Goals:**
- Generated projects use the pipeline layout by default (`usePipeline=true`), with no hand edits.
- `usePipeline=false` output is byte-identical to today's template output (D2).
- Generated sources land in the same files: same `targetDirectory`, same `.generator-ignore` and
  `.generated-files-*` (C3).
- `judo.sh` build modes keep their meaning (D8).

**Non-Goals:**
- Changing `judo-tatami-pipeline` or any generator.
- RackInspect-specific edits: scheduler `osgi-liquibase`, test-pom `judo.queryModel.mode`, ai_service module
  removal, Karaf `epsilon-runtime` fragment.
- Removing the workflow layout. That is a later change.
- UI validation. The pipeline has no UI validation stage (known gap, documented).
- Byte-for-byte equality with RackInspect's `pipeline.yaml`. RackInspect is the behavioural reference; D3
  lists the deliberate differences.

## Decisions

### D1: `shouldUsePipeline()` = flag (default `true`) AND model module
`StoredVariableHelper.USE_PIPELINE = "usePipeline"`. `shouldUsePipeline()` returns `true` when unset, the
parsed value otherwise, and **always `false` when `shouldGenerateModelModule()` is false**. Without the model
module there is no pipeline run, so the module poms must keep their own `generate` executions. Every
pipeline branch, in templates and registry, tests only `shouldUsePipeline`.
*Alternative:* two template sets. Rejected: duplicated files that drift apart.

### D2: Branch inside the existing templates; the `else` branch is today's text verbatim
Each affected template wraps only the differing blocks in `{{# if shouldUsePipeline }} … {{ else }} … {{/ if }}`.
Branch tags (`{{# if }}`, `{{ else }}`, `{{/ if }}`) MUST stand alone on their own lines, so Handlebars strips
the line and the `else` branch introduces no whitespace. A tag never shares a line with content; for a one-line
addition such as the version property, the tag lines wrap that line.
Everything new appears only in the pipeline branch or in files registered under `#shouldUsePipeline()`:
- `judo-tatami-pipeline-version` and the UI template version properties;
- the override placeholders;
- the per-actor parameter files.

No unrelated cleanup rides along. The stray space in `<judo-tatami-version>{{ judoTatamiVersion }} </…>`
stays and goes to a separate ticket. `usePipeline` is read like the `generate*Module` flags: from
`generator-parameter.properties` (the generator's `parameterDirectory`) or from plugin `templateParameters`.
The template does not add the key to the generated file (that would change workflow-mode output). The
README documents adding `usePipeline=false` there, and a test generates through that file (template-test).

### D3: `model/pipeline.yaml.hbs` (behaviour per RackInspect, values from today's templates)
- **Stages:** fixed list (`esm2psm`, `psm2asm`, `psm2measure`, `asm2expression`, `asm2query`, `asm2keycloak`,
  `asm2script`, `script2operation`, `asm2rdbms`, `rdbms2liquibase`, `esm2ui`), `engine: ZETA`,
  `parallel: true`.
  - `asm2rdbms.dialects` is rendered by a new helper `dialects(sqlDialects)`: split on `,`, trim, drop
    empties, default `["hsqldb"]` (today's `dialectList` default).
  - `properties` maps the eight `rdbms*` keys.
- **Validation:** `enabled: ${pipeline.validateModels}`, `framework: zeta`.
- **Generator fields**, complete list per entry: `name`, `enabled`, `engine`, `type`, `uris`, `classpath`,
  `contextAccessor`, `scanPackages`, `applications`, `targetDirectory`, `parameterFiles`,
  `templateParameters`, `validateChecksum`. Sources:
  - `uris`, `type`, `templateParameters`, `scanPackages`, `contextAccessor`, `applications`: today's
    `generate` executions in the module poms.
  - `classpath`: today's plugin `<dependencies>` of those executions, plus the helper URIs the old shared
    plugin realm supplied implicitly (`sdk-core-operation` for internal/app, `sdk-core-osgi` for app;
    found empirically by RackInspect).
  - `engine`: `psm` or `ui`.
- **PSM generators:** `psm-sdk`, `psm-internal`, `psm-rest`, `psm-app`. Each is guarded by its
  `shouldGenerate*Module` flag.
- **Model inputs:** the plugin execution sets `config`, `esm` (`${maven.multiModuleProjectDirectory}/model/${model-name}.model`,
  or the `esmModel` override that today's `model/pom.xml.hbs` honours), `modelVersion` (`${model-version}`) and
  `destination` (`${project.basedir}/target/generated-resources/model`). It stays inside the existing
  `create-models` profile (`!skipModels`), as in the reference. So do the D4b clean filesets: `-DskipModels`
  must not delete sources it will not regenerate. Without `esm` the mojo logs "No ESM model
  specified" and silently builds nothing.
- **UI generators:** `{{# each actorTypes }}`, frontend/e2e flag-guarded.
  - Names are `ui-react-<actorPath>`, `ui-typescript-rest-<actorPath>`, `ui-e2e-<actorPath>`, so they stay
    unique with several actors. *Deliberate difference from RackInspect's unsuffixed single-actor names.*
  - `classpath`: the subset the reference proved sufficient (ui-react and ui-typescript-rest:
    `judo-ui-typescript-rest-commons`; ui-e2e: `judo-ui-react` + `judo-ui-typescript-rest-commons`), not the
    full plugin `<dependencies>`.
  - `templateParameters` for ui-react are today's actor-pom values, rendered from the **same template
    parameters and defaults** as `frontend-react/actor/pom.xml.properties-definition.fragment.hbs`: `appVersion`,
    `muiLicensePlan` and `appScope` (only when set), the override directory (`overrideDirectory` when it is a
    plain path relative to `frontend-react`, default `generator-overrides`; Maven expressions such as
    `${project.parent.basedir}` do not resolve in the model module, so such a value is a documented migration
    item), plus `uiMetaVersion`, `nodeInstallDir`, `appModelName`,
    `nodeVersion`. Add `pnpmVersion` (the old plugin received it camel-cased from the pom). The e2e
    `targetDirectory` follows the same default as today's `${generation-target}`. A project that set any of
    these parameters gets the same UI output in both modes. A project that overrode the actor fragment itself
    moves that override to the pipeline fragment (migration).
  - Single-actor application mode changes only `Web-ContextPath`, not directories, so no branch is needed. A
    test scenario covers it.
- **Customisation hooks:** every generator entry is its own fragment, overridable (replaced) through
  `generator-overrides`:
  - `model/pipeline.yaml.generator-psm-sdk.fragment.hbs`, `…-psm-internal…`, `…-psm-rest…`, `…-psm-app…`;
  - `…-ui-react…`, `…-ui-typescript-rest…`, `…-ui-e2e…`, rendered once per actor with the actor in context;
  - `model/pipeline.yaml.extra-generators.fragment.hbs` (empty).

  A project changes a generator (e.g. RackInspect's extra `judo-psm-generator-sdk-core-guice` URI and
  `guicePrefix` on psm-internal, added by its own #38) by overriding that one fragment.
- **Template variables:** `GeneratorWork` resolves template variables from the **model module's** project
  properties first, then `templateParameters`, then parameter files. The old per-module plugins saw their own
  module's properties, camel-cased. The model pom therefore carries the properties the generators read today
  (node/pnpm, UI template versions). A project that fed further variables through module-pom properties moves
  them to the generator fragment or to `model/pom.xml.extra-properties.fragment.hbs` (migration).
- **Dialect shape:** each dialect renders as a map entry `- name: <dialect>`. `YamlConfigLoader.parseDialects`
  silently drops non-map items and the translator then falls back to the default dialect. The content test
  parses the YAML and asserts the names.
- **Overrides:** both override URIs are always listed (`../frontend-react/generator-overrides/ui-react`,
  `…/ui-typescript`), backed by D5. *Deliberate difference from RackInspect, which dropped
  `ui-typescript` because the folder was missing.*

### D4a: Generated files the build needs are tracked, not gitignored
The generated root pom's `synchronize-application-gitignore` keeps every application-generated file out of
`application/.gitignore` only if it matches `ignoredFiles` (today `pom.xml,**/pom.xml,**/gitkeep,…feature.xml`).
In pipeline mode, `ignoredFiles` gains `model/pipeline.yaml` and `**/generator-parameter.properties`. A fresh
clone then has the pipeline config and the parameter files without running a generate first. Without this the
mojo would fall back to "Pipeline config not found — using defaults".

### D4b: `clean` must not wipe what the model module generated
The PSM generators write into `../sdk|internal|rest/target/generated-sources`. A reactor `mvn clean install` runs
each module's `clean` in turn, so `sdk|internal|rest` would delete the sources that `application/model` produced
earlier in the same build. In pipeline mode:
- the `maven-clean-plugin` default execution of `sdk|internal|rest` excludes `generated-sources/**`;
- `application/model`'s `clean` gets filesets that delete `../sdk|internal|rest/target/generated-sources`.

The model module is ordered first by the reactor (they depend on it), so stale sources are still removed
exactly once per clean build. `judo.sh` never runs `clean`, which is why RackInspect did not hit this.

### D4c: Model-pom customisation hooks
Today `model/pom.xml.hbs` has no fragment includes, so a project-specific model-pom change (e.g. RackInspect's
CLI profile) can only be kept with `.generator-ignore`. That is exactly what blocks migration. The pipeline
branch adds `model/pom.xml.extra-properties.fragment.hbs`, `model/pom.xml.extra-plugins.fragment.hbs` and
`model/pom.xml.extra-profiles.fragment.hbs` (empty by default) in the template's fragment convention.

### D4: Model-module properties (pipeline branch of `model/pom.xml.hbs`)
- Alias properties `pipeline.validateModels = ${validateModels}` and
  `pipeline.validateChecksum = ${validateChecksum}`, so `-D` overrides reach the raw-property reader.
- `node-version`, `pnpm-version`, `node-install-dir` (same values and defaults as
  `frontend-react/pom.xml.hbs`), and `judo-ui-react-template-version`,
  `judo-ui-typescript-rest-template-version`, `judo-ui-e2e-template-version` from the same parameters that
  `frontend-react/pom.xml.hbs` and `e2e/pom.xml.hbs` use. RackInspect defines all six in its model pom;
  without them config loading fails with "Undefined property".
- No enforcer guard: Maven resolves plugin versions while planning the project, before any mojo runs, so an
  enforcer rule cannot run before a blank `<version>` fails. A project whose `judo-version.properties` predates
  the key therefore fails at plugin resolution, with Maven naming `judo-pipeline-maven-plugin` and its empty
  version. The README maps that error to its remedy, `judo.sh update`, which writes the key from `versions`
  (RackInspect's update produced it, develop `c7e8f227`).

### D5: Placeholders the pipeline needs (pipeline mode only)
- `frontend-react/generator-overrides/ui-react/gitkeep` and `…/ui-typescript/gitkeep`. The name follows the
  template convention (`app/src/main/java/gitkeep`), which the generated `synchronizeGitignore`
  `ignoredFiles …,**/gitkeep` keeps out of `.gitignore`. The override URIs then resolve in a fresh clone too.
- Per actor, `frontend-react/<actorPath>/generator-parameter.properties` with a comment header and no keys.
  The pipeline requires every `parameterFiles` entry to exist; the old plugin read the file only if
  present. Users who edit it add it to the actor's `.generator-ignore` (standard JUDO practice). The
  ui-typescript-rest generator uses the same file; ui-e2e lists none, as in the reference.

### D6: Version wiring
- `<judo-tatami-pipeline-version>{{ judoTatamiPipelineVersion }}</…>` goes into
  `pom.xml.judo-properties-definition.fragment.hbs`, inside `{{# if shouldUsePipeline }}`.
- The template's root pom gets a `judo-tatami-pipeline-version` pin. The test pom passes
  `judoTatamiPipelineVersion` in the application execution and in the root (plugin-level) configuration.
- Generated projects read `judo-version.properties` (`properties-maven-plugin`), and its keys reach the
  templates camel-cased (`judo-tatami-version` -> `judoTatamiVersion`; RackInspect's reference relies on the
  same mapping for `pnpm-version` -> `pnpmVersion`). `judo.sh update` writes the keys from `versions`, which
  carries `judo-tatami-pipeline-version` (`890915fa`). Evidence: RackInspect's `judo.sh update` wrote the key
  (develop `c7e8f227`). A task re-proves the chain on generated Northwind; D4's enforcer covers stale files.

### D7: Verification
- `mvn clean install` (Java 21) must actually build the generated Northwind project. Today the invoker's
  `projectsDirectory` is `${generatedProjectDirectory}` and `cloneProjectsTo` is `${integrationTestDirectory}`,
  both defined nowhere, and the invoker report is empty. Task 1.0 sets both to defined paths with
  `pomIncludes` = `pom.xml` (so the generated root is the invoked project, not `*/pom.xml` children) and proves
  it with a non-empty, green invoker report before anything else relies on it.
- Content assertions (no `generate` goal, generator entries per actor, …) are a JUnit test in the template-test
  module that reads the generated trees in the `test` phase. `requireFilesExist` cannot check content.
- C2 regression: generate Northwind with `usePipeline=false` using the **current develop template** (baseline,
  committed as a test resource) and the changed template. Exclude the derived `.generated-files*` checksum
  files, normalise `[0-9]{8}_[0-9]{6}_[0-9a-f]{8}_[A-Za-z0-9_]+` to `V`, then `diff -r`. The diff must be
  empty.

### D8: judo.sh modes and skip switches in pipeline mode
All generation now runs in the model module, so the existing switches are mapped onto generator `enabled:`
aliases defined in the model pom. Each defaults to `true` and is set to `false` by a profile activated by the
existing property:

The aliases are pom properties that default to `true`. The plugin reads raw pom properties, so a `-D` on the
alias itself would be ignored. Each alias is switched off only by a **profile** that a skip property activates:

| Alias (generator `enabled:`) | Profile activated by | Generators |
|---|---|---|
| `pipeline.generate.psm` | `skipGeneratePsm` (new) | psm-sdk, psm-internal, psm-rest, psm-app |
| `pipeline.generate.uiReact` | `skipGenerateFrontendReact`, `skipFrontendReact`, `skipReact`, `skipFrontendModel` | ui-react-* |
| `pipeline.generate.uiServices` | `skipGenerateServices`, `skipFrontendReact`, `skipReact`, `skipFrontendModel` | ui-typescript-rest-* |
| `pipeline.generate.uiE2e` | `skipGenerateE2E`, `skipE2E` | ui-e2e-* |

The existing switches keep their meaning. The frontend module-removal switches (`-F` = `-DskipReact
-DskipFrontendModel`, `-DskipFrontendReact`) also stop the React and services generators, and `-DskipE2E` stops
the e2e ones. `-F` alone does not skip e2e generation, as today `-F` does not skip the e2e module. `esm2ui` itself
still runs (about 4 s).

`judo.sh.hbs`, pipeline branch only:
- the frontend-only build runs `install -f application/model -DskipGeneratePsm` before frontend-react.
  *Deliberate improvement over the reference*, which regenerates PSM sources there too.
- `-a` (application only) is **unchanged**, as in the reference: it builds `app` against installed artifacts
  with `-DskipModels`. A new custom operation needs a build that includes `application/model` (documented).
  Adding `model` to `-a` would rerun every generator and compile against a stale installed sdk.
- `-M` (`skipModels`) now also skips generation (the pipeline runs inside the `create-models` profile), and
  `judo.sh` prints one line saying so. **Behaviour change:** today `-M` still generates code in each module from
  the installed model artifact; in pipeline mode it relies on the sources of a previous full build (they
  survive because the clean filesets sit in the same profile). `-M` after `judo.sh prune` or a fresh clone
  therefore needs one full build first. Documented.

*Trade-off:* `-DdialectList=…` (including reckless mode's `-DdialectList=$dbtype`), `-DuseCache` and
`-Drdbms*` no longer affect model generation. In reckless mode the database that judo.sh starts must be one of
the project's `sqlDialects`. Dialects are
rendered into `pipeline.yaml` from `sqlDialects` at generation time, the pipeline has no cache switch, and
`rdbms*` are read as raw pom properties. A `dialectList` override in `pom.xml.model-properties-definition.fragment`
likewise has no effect on the pipeline; projects change `sqlDialects` and regenerate. Documented, as
RackInspect did.

### D9: Input-form call actions never self-target (judo-tatami-client esm2ui, ETL + Zeta; scope expansion)
Root cause (diagnosis spike 2026-12-04, `.orchestra/features/adopt-yaml-pipeline/spike-root-cause.md`):
- The JNG-6004 "recursive outputs" rule (`634b62b62`, 2024-11) sets an output page's operation-call action to
  target **the output page being built** when the called operation's input target equals the page operation's
  input target:
  - ETL: `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/ui/operationFormOutput.etl:51-52`;
  - Zeta port: `judo-tatami-esm2ui/.../zeta/transformations/ui/OperationFormOutputTransformations.java:345-361`.
- JNG-6004 ("Recursive mapped output views cause build errors", Done) introduced it to stop an operation whose
  output type exposes the same operation from generating output pages without end: the recursive call action
  reuses the current output page. For a parameterless operation this is a meaningful in-place re-run, which
  ui-react renders as `navigate(routeTo<Self>)` and which compiles.
- For an operation with an input form (`OpenOperationInputFormActionDefinition`), a self-target is meaningless.
  ui-react's input-form fragment then calls an opener that only dialogs declare, which is the TS2552.
- ETL and Zeta produce the identical defect. The OrderInfo copy escapes only through an evaluation-order accident:
  it is built re-entrantly and then overwritten.

Fix, in both engines together (doctrine "ETL and Zeta move together"): apply the self-target only when the called
operation has no input parameter.
- ETL `operationFormOutput.etl:51`: `if (not operationForm.hasInputParameter() and op?.input?.target == …)`.
- Zeta `OperationFormOutputTransformations.java:359`:
  `if (!EsmOperationFormExtensions.hasInputParameter(operationForm) && opInputTarget == formOpInputTarget)`.
- With the guard the recursion protection stays: an input-form action targets the input page, never a new output
  page, so generation still terminates (spike, patched runs).
- Update the rule's rationale comment in `OperationFormOutputTransformations.java` (~348-361; ETL-mirror and
  Epsilon null-semantics note) and record the shared change in `docs/ETL_ZETA_DIFFERENCES.md` (or as an intended
  shared change).

Blast radius (patched copies, both engines):
- Northwind: exactly 2 actions change, the `changeShipment` call copies on the InternationalOrderInfo output page
  for InternalUser and AuthInternalUser. They now target `_sRFjSvKf…/OperationUnmappedInputPageDefinition`.
- 0 changed lines for the 9 judo-tatami-tests models and RackInspect (13 legitimate self-targets kept).
- 0 judo-ui-react itest fixtures affected.

judo-ui-react-template is not changed. A defensive generation-time guard there is an optional follow-up ticket.

Regression:
- an ETL+Zeta dual test in `judo-tatami-esm2ui-etl/.../dual/` (`runDualOn(NorthwindEsmModel.fullDemo())`) asserts
  the 2 targets in both engines, plus the invariant "no `OpenOperationInputFormActionDefinition` /
  `OpenOperationInputSelectorActionDefinition` action targets its container";
- a pin test keeps the parameterless self-target on a **checked-in** copy of the ActionGroupTest ESM model in
  judo-tatami-client test resources, so it runs in the module's standalone CI;
- a blast-radius test compares every output-page call target of the judo-tatami-tests models with a golden
  captured before the fix. It reads `../../judo-tatami-tests/models` and skips when they are absent (as
  `Esm2UiTatamiModelsOrderTest` does), so it runs only in the integrated rank build. Trade-off: documented.
- downstream, the template-test's generated Northwind build turns green (TP-20).

### D10: Feature versions reach generation, in order, without leaking
- **Ordering.** judo-tatami-client is rank 8; judo-tatami-pipeline and the template are both rank 10;
  judo-tatami-tests is rank 11. There is no dependency edge from the template to judo-tatami-pipeline, so the
  order is enforced by the run, not by the graph:
  - this feature runs in `headless` execution mode, where `orchestra.executor.execute_feature` executes the modules
    of a rank **sequentially**; feature-ship drives rank 10 as judo-tatami-pipeline first, then the template;
  - the template's task 1.0b is gated on judo-tatami-pipeline being DONE with a published feature CI version.
- **Who fills the override file.** Template task 1.0b creates `src/test/resources/feature-versions.properties`
  from the feature CI versions of judo-tatami-client and judo-tatami-pipeline (from `./project.py -fv` on the
  feature branch). The feature-ship driver supplies the two version strings in the template agent's prompt.
- **Template-test.** `update-judo-versions` (validate phase) rewrites
  `target/test-classes/esm/root/judo-version.properties` from the judo-versions channel. On the feature branch a
  `feature-versions` profile, activated by the existence of `src/test/resources/feature-versions.properties`, runs
  a `maven-antrun-plugin` `<propertyfile>` step in the `initialize` phase. It writes the file's keys
  (`judo-tatami-client-version`, `judo-tatami-pipeline-version`) over the rewritten file, so every fresh
  `clean install` re-applies them. Properties files outrank `templateParameters` in `EsmProjectGenerateMojo`, so
  the generated Northwind uses them.
- **No leak to develop, sequenced with the merge order.** The file must stay while the upstream fixes exist only
  as feature builds; deleting it earlier sends the template-test back to the unfixed develop esm2ui. So:
  - the file stays through the integrated build and PR creation;
  - in the rank-ordered merge handoff, after the judo-tatami-client and judo-tatami-pipeline PRs are merged and
    their develop versions are in the judo-versions channel, the template's last commit before its own merge
    deletes the file (task 8.5) and re-runs the template-test on the channel.

  The profile is inert without the file. This is a manual handoff step; feature-ship prints it in the merge
  sequence.
- **judo-tatami-tests.**
  - The root `pom.xml` has no `judo-tatami-pipeline-version`, and the test projects' generator configuration
    passes no `judoTatamiPipelineVersion`.
  - `models/*/pom.xml` are generated, by `regenerate-project.sh` from
    `generator-template/src/main/resources/models/model/pom.xml.hbs`. So the parameter goes into that `.hbs`
    (next to `judoTatamiClientVersion`), never into the generated poms.
  - Add the property and add `judo-tatami-pipeline` to its `project-meta.yml` dependencies, so `-fv -up`
    propagates the feature version.
  - `-fv -up` then sets the template, tatami-client and tatami-pipeline feature versions.

### D11: Shared-model adapter races in the parallel workflows (scope expansion 2; JNG-6461)
Design spike with measured reproduction: `.orchestra/features/adopt-yaml-pipeline/spike-threadsafety-design.md`.
There are two confirmed races, both of the form "an adapter is installed on a model while another thread reads it":
1. **Measure ResourceSet, ASM phase (both workflows).** Every `AsmModelAdapter` adds a new `EContentAdapter`
   (`AsmMeasureProvider.java:126`) while Asm2Expression and Asm2Script run concurrently. With 2 threads on fresh
   Northwind: 18 % of iterations threw, and 8 % were silently corrupted.
2. **ESM ResourceSet, phase 2 (YAML pipeline).** `EsmModelCache` installs its `EContentAdapter`, and after its 5 s
   expiry removes and re-installs it, while esm2psm, esm2ui and the generators read the ESM. 2 of 450 warm runs
   failed; 100 of 100 failed with expiry 0.

Pure concurrent reads race only on objects that already carry an adapter and have no settings array yet. Today
that is benign (measure is materialized; ESM reads allocate nothing; PSM carries no adapter): residual risk.

Fix (tested on patched copies; every failing harness mode went to 0):
1. **judo-meta-expression-asm** (`AsmMeasureProvider`): replace the anonymous per-call adapter with a nested
   `MeasureChangeDispatcher extends EContentAdapter`.
   - A static `of(ResourceSet)` looks it up or attaches it under `synchronized (resourceSet)` on the **measure**
     ResourceSet. This is the same idiom as `ExpressionResourceIndex.of`, but a different ResourceSet, so there is no
     shared monitor.
   - Handlers are kept in a `CopyOnWriteArrayList`. Dispatch keeps today's switch logic per handler. A `null` handler
     is **not registered**: today's `setMeasureChangeHandler(null)` installs an adapter that early-returns, so
     nothing must be dispatched to it (the spike overlay's unconditional `add` would NPE). No API change.
   - The first `MeasureAdapter` construction blocks on the lock until the single install has finished. In both
     layouts every concurrent measure reader is such a construction or starts after it.
2. **judo-meta-esm** (`EsmModelCache.registerCacheContentAdapterForResource`): make it idempotent.
   - Under `synchronized (resourceSet)`, reuse an existing `CacheContentAdapterForResourceSet` and rebind its
     `cache` (made `volatile`). Add an adapter only when none exists.
   - Never remove and re-add: expiry rebuilds the cache maps but no longer walks the model.
3. **judo-tatami-pipeline** (`AbstractPipelineWorkflow.startPipeline`): right after `setupWorkParameters()` and before
   the phases are built, when `runInParallel` and an `EsmModel` is present, call
   `EsmModelCache.getCache(esm.getResourceSet())` once. The install then runs single-threaded before phase 2.
   - The pins `judo-meta-esm-version` and `judo-meta-expression-asm-version` (dependencyManagement) fix the
     `judo-pipeline-maven-plugin` realm.
4. **judo-tatami** (legacy workflow plugin): pin `judo-meta-expression-asm-version`, which the
   `judo-tatami-workflow-maven-plugin` dependencyManagement fixes. The `usePipeline=false` rollback path gets the
   measure fix.
5. Downstream: the template (`feature-versions.properties`: `judo-tatami-pipeline-version`, `judo-tatami-version`)
   and judo-tatami-tests pick up the new feature builds.

Rejected:
- materialize-then-share (does not stop adapter writes: 47 of 300);
- disabling the listener (changes the `MeasureProvider` contract);
- copy per work (breaks trace and output identity);
- serialising works (leaves the ESM race against the generators and the cache re-install).

Regression tests (deterministic; they fail today):
- judo-meta-expression-asm: two adapters or handler registrations on one measure ResourceSet leave exactly ONE
  content adapter on the ResourceSet and on each measure object (today 2); both handlers get `measureAdded`;
  bounded stress (4 threads × 200 fresh ResourceSets) gives no exception and an unchanged dump.
- judo-meta-esm: registering the cache twice for one ResourceSet keeps the SAME adapter instance on every ESM object.
  It needs a small test seam (package-private static hook, or a visibility change on the registration method);
  `CacheContentAdapterForResourceSet` is a private nested class today.
- judo-tatami-pipeline: a parallel `ZetaPipelineWorkflow` run on Northwind leaves exactly one measure content
  adapter (today 4: a deterministic count, independent of the race). For the ESM part, run with validation off, where
  ESM validation does not pre-install the cache, and assert exactly one cache content adapter on the ESM root after
  the run.
- judo-tatami: a parallel legacy-workflow run leaves exactly one measure content adapter (today up to 4).
- Wiring: `dependency:resolve-plugins` / `-X` on the generated project shows the fixed `adapter.asm` and
  `meta.esm.model` versions in both plugin realms.

Residual risks (documented, not in scope):
- read-against-read on PSM if an adapter is ever installed on it;
- untested Ecore lazy caches on the ASM in phase 6;
- the measure-fix layout invariant;
- handler retention (unchanged from today);
- `EsmMeasureProvider` / `PsmMeasureProvider` keep the per-construction pattern. They are not concurrent today;
  follow-up on JNG-6461.

Further hazards found by review round 3, not measured and **out of scope**, each filed as a JNG-6461 sub-ticket:
- phase-4 PSM generators mutate the shared PSM ResourceSet (`PsmModelResourceSupport.setupRelativeUriRoot`:
  `setURIConverter`, `getURIHandlers().clear()/addAll`) concurrently with psm2asm and psm2measure;
- `UiModelCache` remove-then-add adapter registration on the UI model read by the UI generators;
- `EsmModelCache` check-then-act races in its internal maps;
- `ParallelFlowExecutor` drops `Error`s thrown in parallel works, so a phase reports `COMPLETED` (this hides races).

User decision 2026-12-04: ship the measured fix; these four are follow-ups.



### D7 corrections (from the blocked run, 2026-12-04)
- The invoker harness also needs:
  - `projectPostfix=-application` on the application execution (else the application pom shares the root's
    coordinates);
  - `dependency:unpack` of the Northwind ESM into `root/model/northwind.model` (the generated model module
    reads `model/${model-name}.model`);
  - application-execution `parameterFiles` = the root `judo-version.properties` (else version properties render
    empty);
  - invoker skips `skipDocker`, `skipSchemaDocker`, `karafOfflineZip=false`, `skipInstallE2E`.
- Workflow-mode generation (task 1.2) uses explicit `parameterFiles` (root `judo-version.properties` plus
  `workflow-params/generator-parameter.properties`), not a `parameterDirectory`. In
  `EsmProjectGenerateMojo` later sources win (projectProperties < templateParameters < propertiesFiles <
  environment; the `systemProperties` token is not applied by the loop), so the file's `usePipeline=false` wins
  unless an environment variable of the same name is set. The template-test must not set one.
- Fragment templates are `{{> }}` partials and are **not** registered in `fullstack-project.yaml`. Only
  standalone output files (`model/pipeline.yaml`, the `gitkeep` copies, the actor `generator-parameter.properties`)
  are registered.

## Risks / Trade-offs

- [Multi-actor untested by RackInspect] → Northwind has several actor types; the D7 build (after task 1.0) and
  a per-actor entry assertion cover it.
- [`psm-app` writes tracked sources into `app/src/main/java`] → exact old destination; task 7.4 compares
  generated sources file by file against a workflow-mode build.
- [**Partial protection**: a project that lists only some of the affected poms in `.generator-ignore` ends up
  half-migrated] → For example, a protected workflow-mode model pom plus regenerated module poms without
  `generate` gives a build that generates nothing. Mitigations:
  - The migration note names the 10 poms that must move together.
  - The pipeline-mode module poms carry a comment pointing to `application/model/pipeline.yaml`.
  - The release notes call it out.
- [`enabled: ${…}` expansion on generators] → verified for `validation.enabled` in RackInspect, not yet for
  generator `enabled`; task 4.5 checks it before the D8 aliases rely on it.
- [Checksum bookkeeping of the pipeline's `GeneratorWork` vs the old generator plugins] → RackInspect ran
  `judo.sh build -i` green on its existing `.generated-files-*` after the switch (develop `c7e8f227`); task
  7.4 also compares the `.generated-files-*` written by both modes for Northwind.
- [Plugin log noise: `Yaml file not defined …/ui-react/ui-react`] → cosmetic, JNG-6440 issue draft #4.
- [Doubt-review bound overridden by the user (3 cycles, cycle-3 majors folded in but not re-reviewed)] → the
  open risk is carried by stop-gates in the module tasks: 1.0 (the invoker really builds Northwind), 4.5 (generator
  `enabled: ${…}` expansion), 7.7 (schema incremental comparison between modes). Any of them failing stops the
  feature and re-enters planning.
- [Default `true` changes every project's build on its next template bump] → `usePipeline=false` per project.

## Migration Plan

1. Release the template with `usePipeline` defaulting to `true`.
2. A downstream project bumps `judo-esm-fullstack-project-template-version` with `judo.sh update` (this also
   writes `judo-tatami-pipeline-version`) and regenerates.
3. Projects that hand-protected pipeline-related poms (RackInspect):
   - remove **all** of these from `.generator-ignore` / `application/.generator-ignore` together (8 + 2 per
     actor): root `pom.xml`; `application/model/pom.xml`, `frontend-react/model/pom.xml`, `e2e/model/pom.xml`;
     `sdk|internal|rest|app/pom.xml`; `frontend-react/<actor>/pom.xml` and `e2e/<actor>/pom.xml` for every
     actor;
   - a project that protects `judo.sh` (RackInspect does) merges the pipeline branch of `judo.sh` by hand:
     frontend-only model install, `-M` note;
   - **before** regenerating, add an existing hand-written `frontend-react/<actor>/generator-parameter.properties`
     (RackInspect has one with `tablePageLimit` and `useTableRowHighlighting`) to that actor's `.generator-ignore`,
     so the template's empty placeholder does not replace it;
   - delete the hand-written `application/model/pipeline.yaml`, regenerate, and diff;
   - re-apply genuine customisations through the template fragments: model pom fragments, the new
     `pipeline.yaml` fragments of D3. Example: RackInspect's model-pom CLI profile.
   - Customisations of other files (scheduler, test pom, ai_service module removal, Karaf fragment) are not
     touched by this migration and stay protected.
4. Projects not ready: `usePipeline=false` in `generator-parameter.properties`.

Rollback: `usePipeline=false`, or pin the previous template version.
- The database is not touched. The schema content is equal in both modes, but generated RDBMS/Liquibase files
  may differ in table and foreign-key **order**, so switching modes can churn generated schema files and
  `.generated-files-*` checksums. Task 7.4 records the exact per-file differences, and a check runs the schema
  module's incremental comparison between the two modes' models. It must report no change; if it does, this
  is a blocker for the default.
- Customisations moved into the pipeline-only fragments (model-pom fragments, generator fragments) are not
  rendered in workflow mode. A rollback must re-apply them in the workflow-mode poms. The README says so.

## Open Questions

- Keep `useCache` / `dialectList` in pipeline-mode poms (they have no effect there)? Plan: keep them, with a
  comment (D8 trade-off).
- Should `asm2keycloak` always run? Plan: yes, as today's workflow does.

## Doubt Review

Three cycles (the skill's bound). Each cycle ran a single-model `doubt-reviewer` with a clean context and a
cross-model reviewer on `@propose-review-1`. Both got the ARTIFACT and CONTRACT (C1–C9) only.

**Cycle 1** (14 + 10 findings). Fixed:
- missing per-actor parameter files;
- model-module properties (UI template versions);
- UI template parameters;
- gating on the model module;
- the byte-identical `usePipeline=false` branch;
- the `gitkeep` naming convention;
- judo.sh modes;
- the invoker that builds nothing;
- partial-protection migration;
- version fallback;
- the dialects helper;
- the complete generator field list.

Contract misread: C1 means behavioural, not byte, equality with RackInspect, so the per-actor generator names
and the always-listed `ui-typescript` override are deliberate. Noise: single-actor paths (verified: only
`Web-ContextPath` changes).

**Cycle 2** (16 + 8). Fixed:
- plugin `esm`/`modelVersion`/`destination` (without `esm` the mojo silently builds nothing);
- `ignoredFiles` for the generated `pipeline.yaml` and parameter files (D4a);
- reactor `clean` wiping model-generated sources (D4b);
- profile-only alias switching (raw pom properties ignore `-D`);
- UI parameters from the same template parameters;
- `judo.sh` / parameter-file migration;
- model-pom fragment hooks (D4c);
- invoker `pomIncludes`/`cloneProjectsTo`;
- standalone branch tags;
- `-a` kept as in the reference;
- `-F`/`-DskipE2E` mapping;
- the version pin (`890915fa`);
- JUnit content test and test-first helpers;
- baseline definition;
- checksum comparison.

Trade-off: `-Drdbms*` and a `dialectList` fragment override have no effect in pipeline mode (documented).

**Cycle 3** (9 + 6). Fixed:
- dropped the enforcer guard, because plugin versions resolve before any mojo (the README maps the error to
  `judo.sh update`);
- rollback text: fragment customisations and schema-file ordering churn, plus a schema-safety check (task 7.7)
  that blocks the default if the incremental comparison sees a change;
- generator template-variable precedence (model-module properties first; migration note);
- clean filesets inside the `!skipModels` profile, and the `-M` behaviour change documented;
- per-generator fragments, covering RackInspect's own guice generation on psm-internal (its #38);
- dialect map shape asserted on the parsed YAML;
- reference classpath subset;
- `-F` scope corrected;
- invoker goals/skips and the workflow-mode `parameterDirectory` stated.

Trade-offs documented: `overrideDirectory` only as a plain relative path; reckless mode's `-DdialectList`.

**Stop condition:** 3 cycles completed. Every cycle-3 major is folded in, but the reconciled text was not
reviewed a fourth time. The bound was escalated to the user (feature-propose step 3) rather than looped.

### Re-plan review (2026-12-04, after SHIP_IT_BLOCKED at M1.0)

Three rounds, each run by a single-model `doubt-reviewer` with a clean context and by `@propose-review-1` in
parallel, plus one diagnosis spike.

- **Round 1** rejected the first diagnosis (a ui-react self-opener). The self-target was traced to the UI model,
  and the "legitimate recursion" claim and TP-33's premise were disproved (existing fixtures contain self-targets).
- **Round 2** showed the self-target comes from an intentional, ETL-ported rule (JNG-6004), not from an
  inherited-copy lookup. That contradicted an "esm2ui inherited lookup" fix. The open question then went to a
  read-only **diagnosis spike** (pi-dashboard session, `.orchestra/features/adopt-yaml-pipeline/spike-root-cause.md`).
  The spike found:
  - ETL and Zeta produce the same defect;
  - JNG-6004 is about stopping recursive output pages;
  - a self-target is meaningless for input-form actions;
  - the one-guard fix changes exactly 2 Northwind actions and 0 actions in the judo-tatami-tests models and
    RackInspect.
- **Round 3** raised no root-cause objection. It found execution mechanics, all folded in:
  - intra-rank ordering: sequential headless rank 10, plus gate 1.0b;
  - the owner and lifetime of `feature-versions.properties`: 1.0b fills it, 8.5 deletes it in the merge handoff;
  - the judo-tatami-tests `.hbs` source;
  - a standalone TP-31 fixture;
  - no counts in TP-32;
  - the escaped TP-33 regex;
  - TP-34 arms;
  - the comment pointer.

  Unverified: none blocking.

### Re-plan review 2 (2026-12-04, after the 2nd SHIP_IT_BLOCKED at the integrated build)

Three rounds, single-model `doubt-reviewer` and `@propose-review-1` in parallel, plus a design spike with a
measured reproduction harness (`spike-threadsafety-design.md`).
- **Round 1** rejected an install-only lock: install-against-read stays open.
- **Round 2** rejected an install lock plus a pre-install barrier. The legacy workflow also runs the works in
  parallel, ESM and PSM providers share the pattern, dynamic delegation makes reads write, and there is no barrier
  seam. That led to the spike.
- The **spike** measured two races (measure: 18 % thrown / 8 % silently corrupt; ESM cache: 100 of 100 with
  expiry 0) and a tested fix: every failing mode went to 0.
- **Round 3** findings, folded in:
  - null-handler registration;
  - the TP-36 ESM part (validation off, adapter count);
  - a Northwind XMI resource for TP-35;
  - the TP-37 test hook;
  - the monitor wording.

  Rejected as noise: "pipeline-level tests don't fail first". They assert a deterministic adapter count (4 → 1).
  Four further unmeasured hazards are out of scope by user decision (2026-12-04): JNG-6462 to JNG-6465.

