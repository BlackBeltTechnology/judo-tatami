## ADDED Requirements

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

## MODIFIED Requirements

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
