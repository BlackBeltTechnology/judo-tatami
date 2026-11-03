# `Script2Operation.java`

Compiles `ScriptModel` scripts to Java source via `Script2JavaGenerator`, compiles in-memory with embedded compiler, and packages classes into an OSGi bundle stream via TinyBundles.

Exports parameter builder `script2OperationParameter()` and static generator method `executeScript2OperationGeneration(Script2OperationParameter)`.

Emits performance metrics under tags `script-compile` and `script-package`.

No ETL/Epsilon: generation is Java codegen only; unused epsilon deps removed from the module pom.

See change: split-etl-artifacts.
