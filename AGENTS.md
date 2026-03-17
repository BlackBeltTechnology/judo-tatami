# JUDO Tatami - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-tatami
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4 with Maven Wrapper (`./mvnw`)

1. JUDO Tatami is the model transformation pipeline engine for the JUDO platform, converting high-level source models into deployable application artifacts (database schemas, API operations, security configurations).
2. Transformations are implemented using Eclipse Epsilon's EOL (Epsilon Object Language) scripting, not imperative Java code — each transformation module contains `.eol` scripts under `src/main/epsilon/`.
3. The pipeline flows through three abstraction layers: PSM (Platform Specific Model) → ASM (Architecture Specific Model) → LSM (Logical Storage Model, including RDBMS/Liquibase/OpenAPI).
4. All core modules are packaged as OSGi bundles for deployment in Apache Karaf containers, with a Maven plugin providing a standalone build-time interface.
5. A workflow engine orchestrates transformation steps with support for sequential and parallel execution, conditional flows, metrics collection, and transformation tracing.

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-tatami/
├── judo-tatami-esm2psm/                  # ESM → PSM transformation (Epsilon)
├── judo-tatami-esm-validation/           # ESM model validation
├── judo-tatami-expression-esm-validation/ # Expression validation for ESM
├── judo-tatami-asm2script/               # ASM → Script transformation
├── judo-tatami-script2operation/         # Script → Operation API (compiles to OSGi JAR)
├── judo-tatami-workflow/                 # Core workflow engine
├── judo-tatami-workflow-osgi/            # OSGi adapter for workflow
├── judo-tatami-workflow-maven-plugin/    # Maven plugin for workflows
├── judo-tatami-workflow-maven-plugin-docs/ # Maven plugin documentation
├── judo-tatami-workflow-maven-plugin-test/ # Maven plugin integration tests
├── judo-tatami-karaf-features/           # Karaf feature descriptors (30+ features)
├── .github/workflows/                    # CI/CD pipeline definitions
├── openspec/                             # OpenSpec configuration
├── .claude/                              # Claude Code skills
└── pom.xml                               # Parent POM (all config, dep management)
```

## Core Modules

### Transformation Modules

| Module | Type | Purpose |
|--------|------|---------|
| `judo-tatami-esm2psm/` | bundle | Transforms ESM to PSM using Epsilon EOL scripts. Contains scripts in `src/main/epsilon/` for type mapping, actor handling, structure, constraints, operations, derived properties. |
| `judo-tatami-asm2script/` | bundle | Transforms ASM to Script model using `AsmJclExtractor` to extract JCL code from ASM. |
| `judo-tatami-script2operation/` | bundle | Generates Java operation classes from Script model, compiles them at runtime using Java Embedded Compiler, and packages them as an OSGi bundle using TinyBundle. |

### Validation Modules

| Module | Type | Purpose |
|--------|------|---------|
| `judo-tatami-esm-validation/` | bundle | ESM model structural validation |
| `judo-tatami-expression-esm-validation/` | bundle | Expression-level validation for ESM models |

### Workflow & Orchestration

| Module | Type | Purpose |
|--------|------|---------|
| `judo-tatami-workflow/` | bundle | Core workflow engine. Contains `AbstractTatamiPipelineWorkflow`, `DefaultWorkflow`, `EsmDefaultWorkflow`, `PsmDefaultWorkflow`, `WorkflowHelper`, `CheckWork`, and metrics. |
| `judo-tatami-workflow-osgi/` | bundle | OSGi service adapter for deploying workflow in Karaf |
| `judo-tatami-workflow-maven-plugin/` | maven-plugin | Maven plugin with goals: `esm-default-workflow`, `psm-default-workflow`, `default-workflow` |
| `judo-tatami-workflow-maven-plugin-docs/` | jar | AsciiDoc documentation for the Maven plugin |
| `judo-tatami-workflow-maven-plugin-test/` | jar | Integration tests for the Maven plugin |

### Deployment

| Module | Type | Purpose |
|--------|------|---------|
| `judo-tatami-karaf-features/` | pom | Karaf feature XML defining 30+ OSGi features for the entire transformation pipeline |

## Technology Stack

### Core Technologies

- **Eclipse Epsilon** (v2.8.0) — Model transformation engine; EOL scripts define transformation rules
- **Apache Karaf** (v4.4.7) — OSGi container for runtime deployment
- **Apache Felix** (`maven-bundle-plugin` v3.5.0) — OSGi bundle packaging
- **Google Guice** (v5.1.0) — Dependency injection
- **Google Guava** (v30.0-jre) — Core utilities
- **Java Embedded Compiler** (v1.1.0) — Runtime Java compilation (JDT and ECJ backends)
- **CXF** (v3.5.6) with **Jackson** (v2.17.2) — REST/JSON support
- **Lombok** (v1.18.34) — Boilerplate reduction

### External Model Dependencies (judo-meta-*)

These are the metamodel libraries consumed by transformations:

| Dependency | Purpose |
|-----------|---------|
| `judo-meta-esm` | Editor Specific Model metamodel |
| `judo-meta-psm` | Platform Specific Model metamodel |
| `judo-meta-asm` | Architecture Specific Model metamodel |
| `judo-meta-jql` | JUDO Query Language model |
| `judo-meta-expression` | Expression model with ASM/ESM/PSM adapters |
| `judo-meta-measure` | Measurement model |
| `judo-meta-rdbms` | Relational Database model |
| `judo-meta-liquibase` | Database migration model |
| `judo-meta-keycloak` | Security/IAM model |
| `judo-meta-script` | Script model |
| `judo-meta-jcl` | JUDO Code Language model |

### External Transformation Dependencies

- **judo-tatami-core** — Core transformation infrastructure (WorkFlowEngine, Work, WorkFlow, TransformationContext, AbstractTransformationWork)
- **judo-tatami-base** — Additional transformation steps not in this repo (PSM→ASM, ASM→RDBMS, ASM→Expression, ASM→Keycloak, PSM→Measure, RDBMS→Liquibase)
- **judo-tatami-util** — Shared transformation utilities

### Build & Quality

- **Maven Surefire** (v3.5.1) — Test runner
- **JUnit 5 Jupiter** (v5.5.1) — Test framework
- **Mockito** (v4.8.0) — Mocking framework
- **Hamcrest** — Assertion matchers
- **JaCoCo** (v0.8.12) — Code coverage
- **SonarQube** (v3.9.1) — Static analysis (on `develop` branch)

## Build Commands

```sh
# Full build with all modules
./mvnw clean install -P modules

# Run all tests
./mvnw clean test -P modules

# Run a single module
./mvnw clean install -pl judo-tatami-workflow

# Run a single test class
./mvnw test -P modules -pl judo-tatami-esm2psm -Dtest=Esm2PsmTypeTest

# Run a single test method
./mvnw test -P modules -pl judo-tatami-esm2psm -Dtest=Esm2PsmTypeTest#testCreateType

# Skip tests
./mvnw clean install -P modules -DskipTests
```

> **Note:** The `-P modules` profile is required for all multi-module operations. Without it, only the parent POM is processed.

### Maven Profiles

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

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM with all dependency management, plugin configuration, and profiles |
| `logback-test.xml` | Shared Logback configuration for all module tests |
| `install_tatami.karaf` | Karaf installation script for deploying features |
| `judo-tatami-karaf-features/src/main/feature/feature.xml` | Karaf feature descriptor defining all OSGi features |
| `.github/workflows/build.yml` | Main CI/CD pipeline (build, test, deploy, release) |

## Development Environment

**Required:**

- Java 21 JDK (Zulu distribution recommended)
- Maven 3.9.4+ (or use `./mvnw` wrapper)
- Access to JudoNG Nexus repository for dependency resolution

**Logback configuration:** All modules reference a shared `logback-test.xml` at the repository root via `${maven.multiModuleProjectDirectory}/logback-test.xml`.

## Git Workflow

- **Main Branch:** `develop`
- **Versioning:** `1.1.0-SNAPSHOT` (development versions use `major.minor.qualifier.date_commitId_branch` format)
- **Branch naming:** `feature/JNG-NUMBER_short_summary` for features, `bugfix/JNG-NUMBER_short_summary` for fixes
- **Every commit must reference a JIRA ticket** (e.g., `JNG-xxx`)
- **CI:** GitHub Actions on `judong` runner, JDK 21 Zulu, 30-minute timeout
- See [CIFLOW.md](.github/CIFLOW.md) for full CI/CD documentation

## Important Notes

1. The `-P modules` Maven profile must be active for any multi-module build or test execution.
2. Many transformation steps (PSM→ASM, ASM→RDBMS, etc.) live in the external `judo-tatami-base` dependency, not in this repository. This repo contains ESM→PSM, ASM→Script, Script→Operation, validations, and the workflow orchestration.
3. Epsilon EOL transformation scripts are in `src/main/epsilon/` and get packaged to `tatami/` in the JAR. When modifying transformations, edit the `.eol` files, not generated Java code.
4. The `TransformationContext` is the central state-sharing mechanism — all Work items read input models from it and write output models back to it.
5. The `Script2Operation` module compiles generated Java code at runtime using the Java Embedded Compiler, producing an OSGi bundle as an `InputStream`.
6. RDBMS transformations support multiple database dialects (HSQLDB, PostgreSQL, Oracle) configured via `dialectList` in `DefaultWorkflowSetupParameters`.
7. Test models are loaded from external resources (`.model` files) — tests are integration-style, running actual transformations against test models.

## Related Documentation

- [README.md](README.md) — Project overview with Mermaid diagrams of the pipeline
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development environment and contribution guidelines
- [CI/CD Flow](.github/CIFLOW.md) — Branching strategy and GitHub Actions workflows
- [judo-community](https://github.com/BlackBeltTechnology/judo-community) — Parent aggregator project
