# Script to Operation Transformation

## Overview

The Script to Operation transformation converts Script model definitions into bound operation implementations.

**Module:** `judo-tatami-script2operation`

**Status:** Zeta implementation pending

## Source and Target Models

- **Source:** Script Model
  - Executable script definitions
  - Abstract operation implementations
- **Target:** Operation Model
  - Bound operation implementations
  - Ready for runtime execution

## Implementation

### ETL Location

```
src/main/epsilon/transformations/
└── script2operation.etl
```

### Zeta Location

```
src/main/java/hu/blackbelt/judo/tatami/script2operation/zeta/
├── Script2OperationZeta.java        # Executor (placeholder)
└── rules/                           # Pending implementation
```

## Usage

### Maven Configuration

```xml
<plugin>
    <groupId>hu.blackbelt.judo.tatami</groupId>
    <artifactId>judo-tatami-workflow-maven-plugin</artifactId>
    <configuration>
        <transformationMode>zeta</transformationMode>
    </configuration>
</plugin>
```

### Programmatic Usage

```java
import static hu.blackbelt.judo.tatami.script2operation.Script2Operation.*;

// Execute transformation
executeScript2OperationTransformation(
    script2OperationParameter()
        .scriptModel(scriptModel)
        .operationModel(operationModel)
        .transformationMode(TransformationMode.ZETA)
);
```

## Transformation Modes

- **EPSILON** - Uses Epsilon ETL engine
- **ZETA** - Uses Java/Zeta engine (currently falls back to Epsilon)
- **DUAL** - Runs both engines and compares results

## See Also

- [Transformation Overview](README.md)
- [ESM to PSM](esm2psm.md)
- [ASM to Script](asm2script.md)
