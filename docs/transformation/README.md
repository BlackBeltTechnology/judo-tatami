# Transformation Documentation

This directory contains documentation for the model transformation rules in judo-tatami.

## Overview

The judo-tatami project implements model-to-model transformations using:

1. **Epsilon ETL** - Eclipse-based transformation language (legacy)
2. **Zeta Java** - Java-based transformation framework (new)

Both engines can be used in parallel with dual mode for validation.

## Transformation Modules

| Module | Source | Target | Description |
|--------|--------|--------|-------------|
| [esm2psm](esm2psm.md) | ESM | PSM | Converts Expression/Service Model to Platform-Specific Model |
| [asm2script](asm2script.md) | ASM | Script | Converts Abstract Model to Script model |
| [script2operation](script2operation.md) | Script | Operation | Converts Script model to Operation model |

## Transformation Modes

The system supports three transformation modes:

- **EPSILON** - Uses Epsilon ETL engine only
- **ZETA** - Uses Java/Zeta engine only (default)
- **DUAL** - Runs both engines and compares results

Configure via:

```xml
<configuration>
    <transformationMode>zeta</transformationMode>
</configuration>
```

Or system property:

```bash
-Djudo.transformation.mode=EPSILON
```

## Rule Documentation Format

Each transformation module has its own documentation file with:

1. **Overview** - Purpose and scope of the transformation
2. **Rule Categories** - Groups of related rules
3. **Rule Details** - Individual rule documentation including:
   - Rule name
   - Source element type
   - Target element type
   - Mapping description
   - Guards/conditions

## See Also

- [AGENTS.md](../../AGENTS.md) - Project documentation
- [README.md](../../README.md) - Project overview
- [design.md](../../openspec/changes/add-zeta-dual-transformation/design.md) - Zeta integration design
