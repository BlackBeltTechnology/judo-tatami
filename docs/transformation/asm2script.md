# ASM to Script Transformation

## Overview

The ASM to Script transformation converts an Abstract Service Model (ASM) into a Script model containing executable script definitions.

**Module:** `judo-tatami-asm2script`

**Status:** Zeta implementation pending

## Source and Target Models

- **Source:** ASM (Abstract Service Model)
  - Contains abstract service definitions
  - Platform-independent representation
- **Target:** Script Model
  - Executable script definitions
  - Used for operation implementation

## Implementation

### ETL Location

```
src/main/epsilon/transformations/
└── asm2script.etl
```

### Zeta Location

```
src/main/java/hu/blackbelt/judo/tatami/asm2script/zeta/
├── Asm2ScriptZeta.java              # Executor (placeholder)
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
import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.*;

// Execute transformation
executeAsm2ScriptTransformation(
    asm2ScriptParameter()
        .asmModel(asmModel)
        .scriptModel(scriptModel)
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
- [Script to Operation](script2operation.md)
