# judo-tatami

[![Build](https://github.com/BlackBeltTechnology/judo-tatami/actions/workflows/build.yml/badge.svg?branch=develop)](https://github.com/BlackBeltTechnology/judo-tatami/actions/workflows/build.yml)

## Introduction

JUDO Tatami is the transformation pipeline engine for the [JUDO platform](https://github.com/BlackBeltTechnology/judo-community). It takes source models (ESM or PSM) and transforms them through a multi-stage pipeline into concrete application artifacts: database schemas, API operations, security configurations, and more.

This repository contains the **pipeline steps** themselves. These steps are assembled into workflows that can be invoked programmatically, via Maven plugin, or within an OSGi/Karaf container. Higher-level projects such as [judo-tatami-jsl](https://github.com/BlackBeltTechnology/judo-tatami-jsl) define complete workflows using these steps.

## Model Processing Pipeline

The transformation pipeline processes models through three layers — PSM (Platform Specific Model), ASM (Architecture Specific Model), and LSM (Logical Storage Model) — progressively lowering abstraction into deployable artifacts.

```mermaid
flowchart TD
    subgraph PSM ["PSM Layer"]
        psm[judo-meta-psm]
    end

    subgraph ASM ["ASM Layer"]
        asm[judo-meta-asm]
        measure[judo-meta-measure]
        jql[judo-meta-jql]
        jql_extract[judo-meta-jql-extract]
        expression[judo-meta-expression]
    end

    subgraph LSM ["LSM Layer"]
        rdbms[judo-meta-rdbms]
        liquibase[judo-meta-liquibase]
        openapi[judo-meta-openapi]
    end

    psm --> asm
    psm --> measure
    psm --> jql
    jql --> jql_extract
    asm --> expression
    measure --> expression
    jql_extract --> expression
    asm --> rdbms
    rdbms --> liquibase
    asm --> openapi
```

## Model Dependencies

Each model is produced by a specific transformation step. The arrows below show which transformation creates each model and what inputs it requires.

```mermaid
graph TD
    subgraph PSM
        meta_psm[judo-meta-psm]
    end

    subgraph ASM
        meta_asm[judo-meta-asm] -->|psm2asm| meta_psm
        meta_measure[judo-meta-measure] -->|psm2measure| meta_psm
        meta_jql[judo-meta-psm-jql] -->|psm2jql| meta_psm
        meta_jql_extract[judo-meta-psm-jql-extract] -->|psm2jql| meta_jql
        meta_jql_extract -->|psm2jql| meta_psm
        meta_expression[judo-meta-expression] -->|jql2expression| meta_asm
        meta_expression -->|jql2expression| meta_measure
        meta_expression -->|jql2expression| meta_jql_extract
    end

    subgraph LSM
        meta_rdbms[judo-meta-rdbms] -->|asm2rdbms| meta_asm
        meta_liquibase[judo-meta-liquibase] -->|asm2liquibase| meta_rdbms
    end
```

## Module Overview

| Module | Purpose |
|--------|---------|
| `judo-tatami-esm2psm` | ESM to PSM transformation (Epsilon scripts) |
| `judo-tatami-esm-validation` | ESM model validation |
| `judo-tatami-expression-esm-validation` | Expression validation for ESM |
| `judo-tatami-asm2script` | ASM to Script transformation |
| `judo-tatami-script2operation` | Script to Operation API generation (compiles + bundles as OSGi JAR) |
| `judo-tatami-workflow` | Core workflow engine orchestrating the full pipeline |
| `judo-tatami-workflow-osgi` | OSGi adapter for the workflow engine |
| `judo-tatami-workflow-maven-plugin` | Maven plugin for executing workflows |
| `judo-tatami-karaf-features` | Apache Karaf feature descriptors |

## Workflow Architecture

The workflow engine coordinates transformations through a `WorkFlowEngine` that executes `Work` items in sequential or parallel flows, sharing state via a `TransformationContext`.

```mermaid
sequenceDiagram
    participant Client
    participant Workflow as AbstractTatamiPipelineWorkflow
    participant Helper as WorkflowHelper
    participant Engine as WorkFlowEngine
    participant Context as TransformationContext

    Client->>Workflow: startDefaultWorkflow()
    Workflow->>Helper: loadModels()
    Helper->>Context: put(EsmModel / PsmModel)
    Workflow->>Helper: createEsm2PsmWork(), createPsm2AsmWork(), ...
    Workflow->>Engine: run(SequentialFlow / ParallelFlow)
    Engine->>Context: Work items read/write models
    Engine-->>Workflow: WorkReport (COMPLETED / FAILED)
    Workflow-->>Client: WorkReport
```

```mermaid
classDiagram
    class WorkFlowEngine {
        +run(WorkFlow) WorkReport
    }
    class WorkFlow {
        <<interface>>
    }
    class SequentialFlow {
        +execute() WorkReport
    }
    class ParallelFlow {
        +execute() WorkReport
    }
    class ConditionalFlow {
        +execute() WorkReport
    }
    class Work {
        <<interface>>
        +call() WorkReport
        +getName() String
    }
    class AbstractTransformationWork {
        +execute()* void
        +withMetricsCollector(WorkflowMetrics)
    }
    class TransformationContext {
        +put(Object value)
        +get(Class~T~) T
        +getByClass(Class~T~) T
    }

    WorkFlow <|.. SequentialFlow
    WorkFlow <|.. ParallelFlow
    WorkFlow <|.. ConditionalFlow
    Work <|.. AbstractTransformationWork
    WorkFlowEngine --> WorkFlow
    AbstractTransformationWork --> TransformationContext
```

## External Dependencies

```mermaid
graph LR
    subgraph External
        Epsilon[Eclipse Epsilon Runtime]
        Guice[Google Guice]
        OSGi[OSGi / Apache Karaf]
        Compiler[Java Embedded Compiler]
    end

    subgraph Tatami
        Transforms[Transformation Modules] --> Epsilon
        Workflow[Workflow Engine] --> Guice
        Bundles[OSGi Bundles] --> OSGi
        Script2Op[Script2Operation] --> Compiler
    end
```

## Context

This project is a building block of the [judo-community](https://github.com/BlackBeltTechnology/judo-community) aggregator project. Check the corresponding documentation to understand how this module fits into the broader ecosystem.

## Contributing

Everyone is welcome to contribute to JUDO! Please read the [CONTRIBUTING](CONTRIBUTING.md) guide for details.

## License

This project is licensed under the [Eclipse Public License - v 2.0](https://www.eclipse.org/legal/epl-2.0/).
