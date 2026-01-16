<!-- OPENSPEC:START -->
# OpenSpec Instructions

These instructions are for AI assistants working in this project.

Always open `@/openspec/AGENTS.md` when the request:
- Mentions planning or proposals (words like proposal, spec, change, plan)
- Introduces new capabilities, breaking changes, architecture shifts, or big performance/security work
- Sounds ambiguous and you need the authoritative spec before coding

Use `@/openspec/AGENTS.md` to learn:
- How to create and apply change proposals
- Spec format and conventions
- Project structure and guidelines

Keep this managed block so 'openspec update' can refresh the instructions.

<!-- OPENSPEC:END -->

# JUDO Tatami - Project Documentation

## Project Overview

**Repository:** BlackBeltTechnology/judo-tatami
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with OSGi bundles

This project contains the model transformation pipeline for the JUDO platform. It transforms source models (ESM - Enterprise Service Model, PSM - Platform Specific Model) into target models (ASM, RDBMS, Script, Liquibase, Keycloak, Measure) using both Epsilon ETL (Epsilon Transformation Language) and high-performance Zeta transformations.

## Coding principles

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. Use clear and concise variable names
8. Follow the Java naming conventions
9. Write modular and reusable code, smaller is better. Avoid to cerate large file, except for the given type of 
definition it is the best practice.
10. Use Javadoc comments for public methods and classes

## Directory Structure

```
judo-tatami/
├── judo-tatami-core/                        # Core transformation framework
├── judo-tatami-common/                      # Common utilities and helpers
│
├── ESM Transformation Pipeline
│   ├── judo-tatami-esm2psm/                 # ESM to PSM transformation
│   ├── judo-tatami-esm-validation/          # ESM model validation
│   └── judo-tatami-expression-esm-validation/ # Expression on ESM validation
│
├── PSM Transformation Pipeline
│   ├── judo-tatami-psm2asm/                 # PSM to ASM transformation
│   ├── judo-tatami-psm2measure/             # PSM to Measure transformation
│   ├── judo-tatami-psm-validation/          # PSM model validation
│   └── judo-tatami-expression-psm-validation/ # Expression on PSM validation
│
├── ASM Transformation Pipeline
│   ├── judo-tatami-asm2rdbms/               # ASM to RDBMS transformation
│   ├── judo-tatami-asm2expression/          # ASM to Expression transformation
│   ├── judo-tatami-asm2keycloak/            # ASM to Keycloak transformation
│   ├── judo-tatami-asm2script/              # ASM to Script transformation
│   ├── judo-tatami-asm2sdk/                 # ASM to SDK generation
│   ├── judo-tatami-asm-validation/          # ASM model validation
│   └── judo-tatami-expression-asm-validation/ # Expression on ASM validation
│
├── RDBMS & Script Pipeline
│   ├── judo-tatami-rdbms2liquibase/         # RDBMS to Liquibase transformation
│   └── judo-tatami-script2operation/        # Script to Operation transformation
│
├── Workflow & Maven Integration
│   ├── judo-tatami-workflow/                # Workflow orchestration framework
│   ├── judo-tatami-workflow-osgi/           # Workflow OSGi support
│   ├── judo-tatami-workflow-maven-plugin/   # Maven plugin for workflows
│   ├── judo-tatami-workflow-maven-plugin-docs/ # Plugin documentation
│   └── judo-tatami-workflow-maven-plugin-test/  # Plugin tests
│
├── Test Models & Integration
│   ├── judo-tatami-northwind-esm/           # Northwind ESM demo model
│   ├── judo-tatami-northwind-psm/           # Northwind PSM demo model
│   └── judo-tatami-itest/                   # OSGi integration tests
│
├── Karaf Runtime & Features
│   ├── judo-tatami-karaf-features/          # Karaf feature definitions
│   └── judo-tatami-karaf-kar/               # Karaf KAR archives
│
└── openspec/                                # OpenSpec change management
```

## Transformation Pipeline

```
ESM (Enterprise Service Model)
  ↓ (judo-tatami-esm2psm)
PSM (Platform Specific Model)
  ↓ (judo-tatami-psm2asm)
ASM (Abstract Semantic Model)
  ├→ (judo-tatami-asm2rdbms) → RDBMS Schema
  │   └→ (judo-tatami-rdbms2liquibase) → Liquibase Changelog
  ├→ (judo-tatami-asm2expression) → Expression Model
  ├→ (judo-tatami-asm2keycloak) → Keycloak Config
  ├→ (judo-tatami-asm2script) → Script Model
  │   └→ (judo-tatami-script2operation) → Operation Implementation
  └→ (judo-tatami-asm2sdk) → SDK Generation
PSM
  └→ (judo-tatami-psm2measure) → Measure Model

Workflow Orchestration
  judo-tatami-workflow → coordinates transformation chains
  judo-tatami-workflow-maven-plugin → Maven integration
```

## Transformation Modules

| Module | Source | Target | Technology | Description |
|--------|--------|--------|------------|-------------|
| **Core Framework** |
| judo-tatami-core | - | - | Java | Core transformation framework and infrastructure |
| judo-tatami-common | - | - | Java | Common utilities, helpers, and shared code |
| judo-tatami-workflow | - | - | Java | Workflow orchestration framework |
| **ESM Pipeline** |
| judo-tatami-esm2psm | ESM | PSM | ETL/Zeta | Transform Enterprise Service Model to Platform Specific Model |
| judo-tatami-esm-validation | ESM | - | Java | ESM model validation |
| **PSM Pipeline** |
| judo-tatami-psm2asm | PSM | ASM | ETL/Zeta | Main transformation from platform model to abstract semantic model |
| judo-tatami-psm2measure | PSM | Measure | ETL | Extract measurement units and definitions |
| judo-tatami-psm-validation | PSM | - | Java | PSM model validation |
| **ASM Pipeline** |
| judo-tatami-asm2rdbms | ASM | RDBMS | ETL/Zeta | Generate relational database schema |
| judo-tatami-asm2expression | ASM | Expression | Java | Build expression model (Java-based) |
| judo-tatami-asm2keycloak | ASM | Keycloak | ETL | Generate Keycloak authentication config |
| judo-tatami-asm2script | ASM | Script | ETL/Zeta | Generate script model for operations |
| judo-tatami-asm2sdk | ASM | SDK | Java | Generate SDK artifacts |
| judo-tatami-asm-validation | ASM | - | Java | ASM model validation |
| **RDBMS & Script Pipeline** |
| judo-tatami-rdbms2liquibase | RDBMS | Liquibase | ETL/Zeta | Generate database migration scripts |
| judo-tatami-script2operation | Script | Operation | Java | Transform script to executable operations |
| **Expression Validation** |
| judo-tatami-expression-esm-validation | Expression+ESM | - | Java | Expression validation on ESM |
| judo-tatami-expression-psm-validation | Expression+PSM | - | Java | Expression validation on PSM |
| judo-tatami-expression-asm-validation | Expression+ASM | - | Java | Expression validation on ASM |

## ETL File Locations

Each transformation module follows this structure:
```
judo-tatami-<source>2<target>/
├── src/main/epsilon/
│   └── transformations/
│       ├── <source>To<Target>.etl   # Main transformation file
│       ├── modules/                  # Domain-specific transformations
│       │   ├── <domain1>.etl
│       │   └── <domain2>.etl
│       └── utils/                    # Utility functions
│           └── <utility>.eol
└── src/test/java/
    └── hu/blackbelt/judo/tatami/<source>2<target>/
        ├── <Source>2<Target>Test.java
        └── <Source>2<Target>WorkTest.java
```

## Technology Stack

### Core Technologies
- **Epsilon Runtime** 2.8.0 - ETL/EOL model transformation engine
- **Eclipse Modeling Framework (EMF)** - Metamodel foundation
- **Apache Felix** 5.1.8 - OSGi bundle plugin

### Testing
- **JUnit 5** - Test framework
- **Hamcrest** - Assertion library
- **Mockito** - Mocking framework

### Build & Quality
- **Maven 3.9.4+** with wrapper
- **JaCoCo** 0.8.12 - Code coverage
- **Lombok** 1.18.34 - Annotation processing

## Key Dependencies

```xml
<epsilon-runtime-version>2.8.0.20250820_074004_d018a661_develop</epsilon-runtime-version>
<judo-tatami-core-version>1.1.4.20250819_223206_e27883c8_develop</judo-tatami-core-version>
<judo-meta-psm-version>1.3.0.20250919_125549_76114348_develop</judo-meta-psm-version>
<judo-meta-asm-version>1.1.4.20250820_074844_0c801b69_develop</judo-meta-asm-version>
<judo-meta-rdbms-version>1.0.2.20250820_074908_e92e146c_develop</judo-meta-rdbms-version>
<judo-meta-liquibase-version>1.0.2.20250820_074950_9d7b02ff_develop</judo-meta-liquibase-version>
```

## Build Commands

```bash
# Standard build
mvn clean install
# or with wrapper
./mvnw clean install

# Run tests only
mvn clean test

# Skip tests
mvn clean install -DskipTests

# Build with specific profile
mvn clean install -Pmodules
```

## Test Files

### PSM2ASM Tests (11 files)
- `Psm2AsmTest.java` - Main transformation test
- `Psm2AsmWorkTest.java` - Work class test
- `Psm2AsmDataTest.java` - Data transformation test
- `Psm2AsmTypeTest.java` - Type transformation test
- `Psm2AsmDerivedTest.java` - Derived attribute test
- `Psm2AsmNamespaceTest.java` - Namespace test
- `Psm2AsmInheritanceTest.java` - Inheritance test
- `Psm2AsmAccessPointTest.java` - Access point test
- `Psm2AsmServiceTest.java` - Service test
- `OperationTest.java` - Operation test
- `AccessPointTest.java` - Actor/access point test

### Other Module Tests
- `Psm2MeasureTest.java`, `Psm2MeasureWorkTest.java`
- `Asm2RdbmsRelationMappingTest.java` and related tests
- `Rdbms2LiquibaseTest.java`, `Rdbms2LiquibaseContentTest.java`
- `Asm2KeycloakTest.java`, `Asm2KeycloakWorkTest.java`
- `Asm2ExpressionTest.java`, `Asm2ExpressionWorkTest.java`

## Code Patterns

### Transformation Execution

```java
// Execute PSM to ASM transformation
Psm2AsmTransformationTrace trace = executePsm2AsmTransformation(
    psm2AsmParameter()
        .psmModel(psmModel)
        .asmModel(asmModel)
);

// Access transformation trace
Map<EObject, List<EObject>> resolvedTrace = trace.getTransformationTrace();
```

### Work Class Pattern

```java
public class Psm2AsmWork {
    private final PsmModel psmModel;
    private final AsmModel asmModel;
    
    public void execute() {
        // Execute transformation
    }
}
```

## Related Projects

- **judo-zeta** - High-performance Zeta validation and transformation framework
- **judo-ng/models** - All metamodel definitions:
  - **judo-meta-esm** - Enterprise Service Model metamodel
  - **judo-meta-psm** - Platform Specific Model metamodel
  - **judo-meta-asm** - Abstract Semantic Model metamodel
  - **judo-meta-rdbms** - RDBMS metamodel
  - **judo-meta-script** - Script metamodel
  - **judo-meta-liquibase** - Liquibase metamodel
  - **judo-meta-keycloak** - Keycloak metamodel
  - **judo-meta-measure** - Measure metamodel
  - **judo-meta-expression** - Expression metamodel (and ESM/PSM/ASM variants)
- **judo-tatami-jsl** - JSL to ESM/PSM workflow using these transformations
- **judo-community** - Parent aggregator project

## OpenSpec Usage

This project uses OpenSpec for change management. See `openspec/AGENTS.md` for:
- Creating proposals
- Change workflow
- Spec format conventions

## ETL-Zeta Model Comparison

The project includes infrastructure for comparing ETL and Zeta transformation outputs. This is useful for validating that both transformation engines produce equivalent models.

### ModelComparator

Each transformation module includes a `ModelComparator` utility class that provides:
- **Order-independent comparison** - Collections matched by identifier, not position
- **Typed difference reporting** - `MissingElement`, `ExtraElement`, `ValueMismatch`, `TypeMismatch`
- **Comparison modes**:
  - `STRICT` - All attributes and references must match exactly
  - `STRUCTURAL` - Element structure must match, annotation differences tolerated (default)
  - `LENIENT` - Major structural elements must match, minor differences allowed

### Configuration via System Properties

```bash
# Enable/disable comparison (default: true)
-Djudo.test.comparison.enabled=true

# Comparison mode (default: STRUCTURAL)
-Djudo.test.comparison.mode=STRICT|STRUCTURAL|LENIENT

# Maximum differences to report (default: 50)
-Djudo.test.comparison.maxDifferences=100

# Output file for diff report (optional)
-Djudo.test.comparison.reportFile=target/comparison-report.txt
```

### Usage in Tests

```java
// Assert models are equivalent (uses configured mode)
ModelComparator.assertEquivalent(expectedModel, actualModel);

// Compare with specific mode
ModelComparator.assertEquivalent(expectedModel, actualModel, ComparisonMode.STRICT);

// Get detailed comparison result
ComparisonResult result = ModelComparator.compare(model1, model2);
if (!result.isEquivalent()) {
    System.out.println(result.getSummary());
    System.out.println(result.getDetailedReport());
}

// Filter differences by type
List<MissingElement> missing = result.getDifferencesOfType(MissingElement.class);
```

### Running Comparison Tests

```bash
# Run with default STRUCTURAL mode
mvn test -Dtest=Psm2AsmDualTransformationTest

# Run with STRICT mode
mvn test -Dtest=Psm2AsmDualTransformationTest -Djudo.test.comparison.mode=STRICT

# Disable comparison (skip comparison tests)
mvn test -Djudo.test.comparison.enabled=false
```

## Zeta Transformation Documentation

For comprehensive documentation on Zeta transformations, including:
- Architecture and rule implementation patterns
- ETL to Zeta conversion patterns
- Common issues and solutions
- Performance testing

See **[agent-docs/ZETA.md](agent-docs/ZETA.md)**

## Important Notes

1. **ETL files are the source of truth** for transformation logic
2. **Tests use the Northwind demo model** from judo-meta-psm
3. **OSGi compatibility** is maintained through Felix bundle plugin
4. **Transformation traces** allow mapping between source and target elements
5. **Validation modules** use Java WorkClass pattern (not EVL)
6. **Model comparison** uses `ModelComparator` with configurable modes and detailed reporting
7. **Zeta rules must cover all source types** - check both main types and subtypes (e.g., StaticData AND StaticNavigation)
