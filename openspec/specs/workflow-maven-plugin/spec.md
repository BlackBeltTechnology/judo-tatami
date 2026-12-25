# workflow-maven-plugin Specification

## Purpose

Exposes the JUDO Tatami transformation workflows as Maven plugin goals, enabling model transformations to run as part of a Maven build lifecycle. Provides three goals for different pipeline entry points.

## Architecture

- `DefaultWorkflowMojo` — `@Mojo(name="default-workflow", defaultPhase=COMPILE)`. Accepts pre-built model file references (`esm`, `psm`, `asm` as `File` parameters) along with a `dialects` map (`Map<String, DialectParam>`) and full transformation configuration. Builds `DefaultWorkflowSetupParameters` and executes the appropriate workflow.
- `EsmDefaultWorkflowMojo` — `@Mojo(name="esm-default-workflow", defaultPhase=COMPILE)`. Loads ESM model via `esmModelFile` path or generates it from a class/method pair (`esmGeneratorClassName`, `esmGeneratorMethodName`). Outputs to `destination` directory.
- `PsmDefaultWorkflowMojo` — `@Mojo(name="psm-default-workflow", defaultPhase=COMPILE)`. Loads PSM model via `psmModelFile` path or generates it from a class/method pair (`psmGeneratorClassName`, `psmGeneratorMethodName`). Outputs to `destination` directory.
- `DialectParam` — Configuration bean for dialect-specific file paths: `rdbms`, `liquibase`, `asm2rdbmsTrace` (with getters/setters).

### Shared Parameters

All Mojos accept: `ignoreEsm2Psm`, `ignorePsm2Asm`, `ignoreAsm2Rdbms`, `ignoreAsm2Keycloak`, `ignoreAsm2Script`, `ignoreScript2Operation`, `ignoreRdbms2Liquibase`, `ignoreAsm2Expression`, `validateModels`, `runInParallel`, `enableMetrics`, `useCache`, `stringMaxLength`, `dialectList`, RDBMS naming/prefix configuration, and generation flags.
## Requirements
### Requirement: ESM workflow Maven goal

The `esm-default-workflow` goal SHALL execute the full ESM-based transformation pipeline during Maven compile phase.

#### Scenario: ESM model from file
- **GIVEN** `esmModelFile` points to a valid `.model` file
- **WHEN** `mvn compile` executes the `esm-default-workflow` goal
- **THEN** the ESM model is loaded and the full pipeline runs, saving output models to `destination`

#### Scenario: ESM model from generator
- **GIVEN** `esmGeneratorClassName` and `esmGeneratorMethodName` are configured
- **WHEN** the goal executes
- **THEN** the generator class is loaded from the project's classpath, the method is invoked to produce an ESM model, and the pipeline runs

### Requirement: PSM workflow Maven goal

The `psm-default-workflow` goal SHALL execute the PSM-based transformation pipeline.

#### Scenario: PSM model from file
- **GIVEN** `psmModelFile` points to a valid `.model` file
- **WHEN** `mvn compile` executes the `psm-default-workflow` goal
- **THEN** the PSM model is loaded and the pipeline runs from PSM→ASM onwards

### Requirement: Default workflow Maven goal

The `default-workflow` goal SHALL accept pre-built model files and dialect-specific configurations.

#### Scenario: Dialect-specific configuration
- **GIVEN** a `dialects` map with entries for `postgresql` and `hsqldb`, each with `rdbms` and `liquibase` file paths
- **WHEN** the `default-workflow` goal executes
- **THEN** pre-existing RDBMS and Liquibase models are loaded from the specified paths

### Requirement: Configuration passthrough

All Maven plugin parameters SHALL be correctly mapped to `DefaultWorkflowSetupParameters`.

#### Scenario: Ignore flags
- **GIVEN** `ignoreAsm2Script` is set to `true` in the plugin configuration
- **WHEN** the goal executes
- **THEN** the ASM→Script transformation step is skipped

#### Scenario: Query ignore flag
- **GIVEN** `ignoreAsm2Query` is set to `true` in the plugin configuration
- **WHEN** the goal executes
- **THEN** the ASM→Query transformation step is skipped

### Requirement: Classpath handling

ESM and PSM generator Mojos SHALL set up the correct classloader including project dependencies.

#### Scenario: Generator class resolution
- **GIVEN** a generator class defined in a project dependency
- **WHEN** `setContextClassLoader()` is called
- **THEN** the generator class is loadable from the thread's context classloader

### Requirement: Query model stage parameter

All workflow Mojos (`DefaultWorkflowMojo`, `EsmDefaultWorkflowMojo`, `PsmDefaultWorkflowMojo`) SHALL accept an `ignoreAsm2Query` parameter, default `false`, and map it to `DefaultWorkflowSetupParameters`.

#### Scenario: Default build writes the query file
- **GIVEN** `ignoreAsm2Query` is not configured
- **WHEN** `mvn compile` executes a workflow goal
- **THEN** the `destination` directory contains `<name>-query.model` next to the ASM and expression models

#### Scenario: Query stage disabled
- **GIVEN** `ignoreAsm2Query` is set to `true`
- **WHEN** the goal executes
- **THEN** no query model is built and no `<name>-query.model` is written

