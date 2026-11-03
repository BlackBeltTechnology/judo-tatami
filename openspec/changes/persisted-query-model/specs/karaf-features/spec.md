## ADDED Requirements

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
