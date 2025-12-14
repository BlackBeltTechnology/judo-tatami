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

# Judo Tatami - Project Documentation

## Project Overview

**Repository:** BlackBeltTechnology/judo-tatami  
**License:** Eclipse Public License 2.0 (EPL-2.0)  
**Java Version:** 21  
**Build System:** Maven with OSGi Bundle Plugin

This project contains the transformation steps which are used to make the full transformation pipeline to create application models from source models for the JUDO platform. This project contains pipeline steps only which can be utilized in workflows defined in other projects (for example [judo-tatami-jsl](https://github.com/BlackBeltTechnology/judo-tatami-jsl)).

## Directory Structure

```
judo-tatami/
├── judo-tatami-common/              # Common utilities (TransformationMode, ValidationMode, ModelComparator)
├── judo-tatami-esm2psm/             # ESM to PSM transformation
├── judo-tatami-asm2script/          # ASM to Script transformation
├── judo-tatami-script2operation/    # Script to Operation transformation
├── judo-tatami-esm-validation/      # ESM model validation
├── judo-tatami-expression-esm-validation/  # Expression ESM validation
├── judo-tatami-workflow/            # Workflow orchestration
├── judo-tatami-workflow-osgi/       # OSGi workflow support
├── judo-tatami-workflow-maven-plugin/      # Maven plugin for workflow execution
├── judo-tatami-workflow-maven-plugin-docs/ # Plugin documentation
├── judo-tatami-workflow-maven-plugin-test/ # Plugin integration tests
├── judo-tatami-karaf-features/      # Karaf OSGi features
├── pom.xml                          # Parent Maven configuration
├── openspec/                        # OpenSpec change management
└── .github/                         # GitHub workflows and templates
```

## Core Modules

### judo-tatami-common

Common utilities shared across transformation modules:

| Class | Purpose |
|-------|---------|
| `TransformationMode` | Enum for transformation execution mode (EPSILON, ZETA, DUAL) |
| `ValidationMode` | Enum for validation execution mode (EPSILON, ZETA, DUAL) |
| `ModelComparator` | EMF model structural comparison utility |
| `PerformanceMetrics` | Transformation timing and memory tracking |

### judo-tatami-esm2psm

Transforms ESM (Entity Service Model) to PSM (Platform Service Model):

| Class | Purpose |
|-------|---------|
| `Esm2Psm` | Main Epsilon ETL transformation executor |
| `Esm2PsmZeta` | Zeta Java transformation executor (placeholder) |
| `Esm2PsmDual` | Dual-mode coordinator for comparison |
| `Esm2PsmWork` | Workflow work unit with mode support |

### judo-tatami-asm2script

Transforms ASM (Abstract Service Model) to Script:

| Class | Purpose |
|-------|---------|
| `Asm2Script` | Main Epsilon ETL transformation executor |
| `Asm2ScriptZeta` | Zeta Java transformation executor (placeholder) |
| `Asm2ScriptWork` | Workflow work unit with mode support |

### judo-tatami-script2operation

Transforms Script to Operation:

| Class | Purpose |
|-------|---------|
| `Script2Operation` | Main Epsilon ETL transformation executor |
| `Script2OperationZeta` | Zeta Java transformation executor (placeholder) |
| `Script2OperationWork` | Workflow work unit with mode support |

### judo-tatami-esm-validation

ESM model validation using EVL constraints:

| Class | Purpose |
|-------|---------|
| `EsmValidation` | Epsilon EVL validation executor |
| `EsmValidationZeta` | Zeta Java validation executor (placeholder) |
| `EsmValidationWork` | Workflow work unit with mode support |

### judo-tatami-expression-esm-validation

Expression validation on ESM models:

| Class | Purpose |
|-------|---------|
| `ExpressionValidationOnEsm` | Epsilon EVL validation executor |
| `ExpressionValidationOnEsmZeta` | Zeta Java validation executor (placeholder) |
| `ExpressionValidationOnEsmWork` | Workflow work unit with mode support |

## Transformation Modes

The project supports dual-mode transformation execution:

- **EPSILON**: Execute using Epsilon ETL/EVL engine only (legacy mode)
- **ZETA**: Execute using Zeta Java engine only (default, high-performance)
- **DUAL**: Execute both engines and compare results (for validation and testing)

## Technology Stack

### Core Technologies
- **Eclipse Modeling Framework (EMF)** - Model foundation
- **Ecore** - Model definition language
- **Epsilon Runtime** - ETL/EVL transformation engine
- **Judo Zeta** - Java-based transformation framework (in progress)
- **Judo Tatami Core** - Core transformation framework

### Runtime
- **OSGi Bundle** - Packaged as OSGi bundles
- **Apache Karaf** - OSGi container support
- **SLF4J** - Logging facade

### Build & Quality
- **Maven** 3.9.4+
- **JaCoCo** - Code coverage
- **SonarQube** - Code quality
- **Lombok** - Annotation processing

## Build Commands

```bash
# Standard build
mvn clean install

# Build specific module
mvn clean install -pl judo-tatami-esm2psm

# Skip tests
mvn clean install -DskipTests

# With Maven wrapper
./mvnw clean install
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `sign-artifacts` | GPG signing for release |
| `release-central` | Maven Central deployment |
| `release-judong` | Internal Judo repository |
| `generate-github-asciidoc-diagrams` | Generate documentation diagrams |

## Model Processing Pipeline

```
ESM → PSM → ASM → Script → Operation
          ↓
       Validation (at each stage)
```

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent Maven configuration with dependency management |
| `*/pom.xml` | Module-specific Maven configurations |
| `*.etl` | Epsilon ETL transformation files |
| `*.evl` | Epsilon EVL validation files |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+

## Git Workflow

- **Main Branch:** `develop`
- **Feature Branches:** `feature/JNG-NUMBER_description`
- **Release Branches:** `release/X.Y.Z`

## Important Notes

1. **Understand EMF/Ecore patterns** before modifying transformation code
2. **Epsilon ETL/EVL** is the current transformation engine; Zeta is being added for performance
3. **Use OpenSpec for significant changes** - See `openspec/AGENTS.md` for proposal workflow
4. **TransformationMode defaults to ZETA** but falls back to EPSILON when Zeta implementations are not available

## Related Projects

- `judo-tatami-core` - Core transformation framework
- `judo-tatami-base` - Base classes and utilities
- `judo-tatami-jsl` - JSL-specific transformations
- `judo-zeta` - Zeta transformation framework
- `epsilon-runtime` - Epsilon execution runtime
