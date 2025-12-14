# judo-tatami

[![Build](https://github.com/BlackBeltTechnology/judo-tatami/actions/workflows/build.yml/badge.svg?branch=develop)](https://github.com/BlackBeltTechnology/judo-tatami/actions/workflows/build.yml)

## Introduction

This project contains the transformation steps which are used to make the full transformation pipeline to create application models from source models for the JUDO platform. This project contains pipeline steps only which can be utilized in workflows defined in other projects (for example [judo-tatami-jsl](https://github.com/BlackBeltTechnology/judo-tatami-jsl))

The orders of steps show the relation between transformation steps source / destination model and how the steps can be chained.

### Model Processing Pipeline

```mermaid
flowchart TD
    subgraph PSM
        A[judo-meta-psm]
    end
    
    subgraph ASM
        B[judo-meta-asm]
        C[judo-meta-measure]
        D{more unprocessed expression?}
        E[judo-meta-jql]
        F[judo-meta-jql-extract]
        G[judo-meta-expression]
    end
    
    subgraph LSM
        H{more dialect?}
        I[judo-meta-rdbms]
        J[judo-meta-liquibase]
        K[judo-meta-openapi]
    end
    
    Start((Start)) --> A
    A --> B
    A --> C
    A --> D
    D -->|Yes| E
    E --> D
    D -->|No| F
    B --> G
    C --> G
    F --> G
    G --> H
    G --> K
    H -->|Yes| I
    I --> J
    J --> H
    H -->|No| Stop((Stop))
    K --> Stop
```

### Model Dependencies

```mermaid
graph TB
    subgraph PSM
        psm[judo-meta-psm]
    end
    
    subgraph ASM
        asm[judo-meta-asm] -->|psm2asm| psm
        measure[judo-meta-measure] -->|psm2measure| psm
        psmjql[judo-meta-psm-jql] -->|psm2jql| psm
        psmjqlext[judo-meta-psm-jql-extract] --> psmjql
        psmjqlext -->|psm2jql| psm
        expression[judo-meta-expression] -->|jql2expression| asm
        expression --> measure
        expression --> psmjqlext
        evaluation[judo-meta-evaluation] --> expression
        query[judo-meta-query] --> evaluation
    end
    
    subgraph LSM
        rdbms[judo-meta-rdbms] -->|asm2rdbms| asm
        liquibase[judo-meta-liquibase] -->|asm2liquibase| rdbms
    end
```

## Transformation Modes

This project supports dual-mode transformation execution:

- **EPSILON**: Execute using Epsilon ETL engine only (legacy mode)
- **ZETA**: Execute using Zeta Java engine only (default, high-performance)
- **DUAL**: Execute both engines and compare results (for validation and testing)

The transformation mode can be configured per-workflow and defaults to ZETA for optimal performance.

## Context

This project is a building block of the [judo-community](https://github.com/BlackBeltTechnology/judo-community) aggregator project. In order to better understand how this module fits into our ecosystem, please check the corresponding documentation!

## Contributing to the project

Everyone is welcome to contribute to JUDO! As a starter, please read the corresponding [CONTRIBUTING](CONTRIBUTING.md) guide for details!

## License

This project is licensed under the [Eclipse Public License - v 2.0](https://www.eclipse.org/legal/epl-2.0/).
