## 1. Implementation
- [x] 1.1 `AbstractTatamiPipelineWorkflow`: PSM validation after esm2psm, parallel and sequential (D6)
- [x] 1.2 `Asm2ScriptWork` / `Script2OperationWork`: Java implementation once per mode, INFO/DEBUG lines (D8)
- [x] 1.3 Remove the dead `UnsupportedOperationException` catch in `EsmValidationWork`, `Esm2PsmWork`, `ExpressionValidationOnEsmWork` (D8)
- [x] 1.4 Docs for `validateModels`; plugin-test runs ESM executions with `validateModels=true`

## 2. Tests (folded TP-7 ... TP-16, TP-32, TP-33)
- [x] 2.1 `EsmDefaultWorkflowPsmValidationTest`, `PsmDefaultWorkflowValidationTest`
- [x] 2.2 `Asm2ScriptWorkJavaImplementationTest`, `Script2OperationWorkJavaImplementationTest`
- [x] 2.3 `EsmValidationWorkNoFallbackTest`, `Esm2PsmWorkNoFallbackTest`, `ExpressionValidationOnEsmWorkNoFallbackTest`
