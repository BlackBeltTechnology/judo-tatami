# workflow-osgi Specification

## Purpose

Provides OSGi integration for the workflow engine, enabling automatic model registration, transformation context management, and bundle lifecycle handling within an Apache Karaf container.

## Architecture

- `TransformationContextRegistrationService` — Interface defining `registerTransformationContext()` and `unregisterTransformationContext()` for managing transformation contexts in OSGi.
- `AbstractTransformationContextRegistrationService` — Base implementation with methods for registering/unregistering models (`registerModel()`, `unregisterModel()`), traces (`registerTrace()`, `unregisterTrace()`), and operation bundles (`registerInputStreamAsBundle()`, `ungisterInputStream()`).
- `DefaultTransformationContextRegistrationService` — Concrete implementation with typed registration methods for each model type: `registerEsmModel()`, `registerPsmModel()`, `registerAsmModel()`, `registerMeasureModel()`, `registerRdbmsModel()`, `registerExpressionModel()`, `registerScriptModel()`, `registerLiquibaseModel()`, `registerKeycloakModel()`, `registerOperation()`.
- `PsmWorkflowProcess` — OSGi `@Component(immediate=true, configurationPolicy=REQUIRE)` with `@Designate(ocd=PsmWorkflowProcessConfiguration.class)`. Manages PSM workflow lifecycle via `activate()` and `deactivate()`. Saves models on failure via `saveFailedModels()`.
- `PsmWorkflowProcessConfiguration` — OSGi configuration interface with properties: `sqlDialect()`, `enableMetrics()`, `ignore*` flags, `stringMaxLength()`, `outputDirectory()`, `validateModels()`, `saveCompletedModels()`, `saveFailedModels()`.
- `PsmWorkflowDefaultPsmModelTracker` — OSGi model tracker that triggers workflow on PSM model registration.
## Requirements
### Requirement: Transformation context registration

The system SHALL register and unregister `TransformationContext` instances as OSGi services.

#### Scenario: Context registration
- **GIVEN** a completed transformation producing a `TransformationContext`
- **WHEN** `registerTransformationContext()` is called with the context and model name
- **THEN** all contained models are registered as individual OSGi services

#### Scenario: Context unregistration
- **GIVEN** a registered `TransformationContext`
- **WHEN** `unregisterTransformationContext()` is called
- **THEN** all associated OSGi service registrations are removed

### Requirement: Model-specific service registration

`DefaultTransformationContextRegistrationService` SHALL register each model type as a properly typed OSGi service.

#### Scenario: ASM model registration
- **GIVEN** a `TransformationContext` containing an `AsmModel`
- **WHEN** `registerAsmModel()` is called
- **THEN** the `AsmModel` is registered as an OSGi service with appropriate properties

### Requirement: OSGi-managed PSM workflow

`PsmWorkflowProcess` SHALL activate the PSM transformation workflow when its OSGi configuration is provided.

#### Scenario: Workflow activation
- **GIVEN** a valid `PsmWorkflowProcessConfiguration` in OSGi ConfigAdmin
- **WHEN** the component is activated
- **THEN** the PSM workflow executes with the configured parameters (dialects, ignore flags, metrics settings)

#### Scenario: Failed model saving
- **GIVEN** a workflow execution that fails
- **WHEN** `saveFailedModels` is `true` in configuration
- **THEN** partial output models are saved to the configured `outputDirectory`

### Requirement: Operation bundle installation

The system SHALL install generated operation JAR bundles into the OSGi framework.

#### Scenario: Bundle installation from stream
- **GIVEN** an `InputStream` representing a generated OSGi operation bundle
- **WHEN** `registerInputStreamAsBundle()` is called with the `BundleContext`
- **THEN** the bundle is installed and started in the OSGi framework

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

