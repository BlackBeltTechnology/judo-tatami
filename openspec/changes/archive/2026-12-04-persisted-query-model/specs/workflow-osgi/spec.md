## ADDED Requirements

### Requirement: Query stage off by default in the OSGi workflow

`PsmWorkflowProcessConfiguration` and `PsmWorkflowDefaultPsmModelTrackerConfiguration` SHALL provide an `ignoreAsm2Query` property whose default is `true`; `PsmWorkflowProcess` SHALL pass it to the workflow parameters, so the in-Karaf process runs no query stage by default.

#### Scenario: Default configuration
- **GIVEN** a `PsmWorkflowProcess` with the default configuration
- **WHEN** the process runs
- **THEN** no `QueryModel` is in the `TransformationContext`

#### Scenario: Stage enabled by configuration
- **GIVEN** the configuration property `ignoreAsm2Query` is set to `false`
- **WHEN** the process runs
- **THEN** the workflow executes the ASM→Query stage

#### Scenario: Tracker forwards the flag
- **GIVEN** the `PsmWorkflowDefaultPsmModelTracker` configuration sets `ignoreAsm2Query` to `false`
- **WHEN** the tracker creates the `PsmWorkflowProcess` configuration for a PSM model
- **THEN** the created configuration carries `ignoreAsm2Query=false`, forwarded as an `ignore*` key
