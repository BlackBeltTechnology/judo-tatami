# karaf-features Specification

## Purpose

Defines Apache Karaf feature descriptors for deploying the JUDO Tatami transformation pipeline as modular OSGi features. Enables selective installation of metamodels, transformations, validations, and the complete workflow.

## Architecture

The `feature.xml` file defines 30+ Karaf features organized into layers:

**Metamodel features** — Each registers a specific metamodel's OSGi bundles:
`judo-tatami-meta-esm`, `judo-tatami-meta-psm`, `judo-tatami-meta-asm`, `judo-tatami-meta-jql`, `judo-tatami-meta-expression`, `judo-tatami-meta-expression-asm`, `judo-tatami-meta-expression-psm`, `judo-tatami-meta-measure`, `judo-tatami-meta-rdbms`, `judo-tatami-meta-keycloak`, `judo-tatami-meta-liquibase`, `judo-tatami-meta-jcl`, `judo-tatami-meta-script`, `judo-tatami-meta-script-asm`, `judo-tatami-meta` (aggregator).

**Core infrastructure features** — `judo-tatami-core`, `judo-tatami-util`, `judo-tatami-java-compiler`.

**Transformation features** — `judo-tatami-esm2psm`, `judo-tatami-psm2asm`, `judo-tatami-psm2measure`, `judo-tatami-asm2expression`, `judo-tatami-asm2script`, `judo-tatami-asm2rdbms`, `judo-tatami-asm2keycloak`, `judo-tatami-rdbms2liquibase`, `judo-tatami-script2operation`.

**Validation features** — `judo-tatami-validation-psm`, `judo-tatami-validation-asm`, `judo-tatami-validation-esm`, `judo-tatami-validation-expression-asm`, `judo-tatami-validation-expression-psm`, `judo-tatami-validation-expression-esm`.

**Master feature** — `judo-tatami-workflow` aggregates all transformation and validation features.
## Requirements
### Requirement: Modular feature installation

Each Karaf feature SHALL be independently installable with its required dependencies.

#### Scenario: Install single transformation
- **GIVEN** a running Karaf container with the feature repository registered
- **WHEN** `feature:install judo-tatami-esm2psm` is executed
- **THEN** the ESM2PSM bundle and its required metamodel features are installed

### Requirement: Complete workflow deployment

The `judo-tatami-workflow` feature SHALL install the entire transformation pipeline.

#### Scenario: Full installation
- **GIVEN** a running Karaf container
- **WHEN** `feature:install judo-tatami-workflow` is executed
- **THEN** all metamodel, core, transformation, and validation features are installed

### Requirement: Feature dependency resolution

Each feature SHALL declare its required dependencies so Karaf resolves the full dependency tree automatically.

#### Scenario: Transitive dependency resolution
- **GIVEN** a feature depending on metamodel features
- **WHEN** the feature is installed
- **THEN** all required metamodel features are automatically resolved and installed first

### Requirement: ASM to Query feature

The feature repository SHALL define a `judo-tatami-asm2query` feature, modelled on its `judo-tatami-asm2expression`
feature. It SHALL install the meta ASM, expression, expression-asm, measure, JQL and query features plus
`judo-tatami-core`, and the `judo-tatami-asm2query` bundle at `${judo-tatami-base-version}`. A
`judo-tatami-meta-query` feature, modelled on `judo-tatami-meta-asm`, SHALL carry the query metamodel bundle.

#### Scenario: Query feature installs
- **GIVEN** a running Karaf container with the feature repository registered
- **WHEN** `feature:install judo-tatami-asm2query` is executed
- **THEN** the `judo-tatami-asm2query` bundle and the query metamodel bundle are installed and resolve

### Requirement: Workflow feature depends on the query feature

The `judo-tatami-workflow` feature SHALL depend on the `judo-tatami-asm2query` feature, as it depends on
`judo-tatami-asm2expression`, so the workflow bundle resolves the `hu.blackbelt.judo.tatami.asm2query` package.

#### Scenario: Workflow feature resolves the query bundle
- **GIVEN** a running Karaf container with the feature repository registered
- **WHEN** `feature:install judo-tatami-workflow` is executed
- **THEN** the `judo-tatami-asm2query` feature is installed and the workflow bundle resolves

