# `Esm2PsmZeta.java`

Java-native ESM → PSM transformation driver, the alternative to the Epsilon ETL
script set.

**Key exports**

- `Esm2PsmZeta()` — constructor; `execute(Esm2PsmZetaParameter)` — instance entry point.
- `executeEsm2PsmTransformation(Esm2PsmZetaParameter)` — static entry point; creates a
  new `Esm2PsmZeta` per call.
- `Esm2PsmZetaParameter` (`@Builder(builderMethodName = "esm2PsmZetaParameter")`) —
  `esmModel`, `psmModel`, `stringMaxLength` (default `65536`), `createTrace` (`false`),
  `parallel` (`true`), `useCache` (`true`), and the five `generate*` switches
  (`generateActors`, `generateOperations`, `generateBehaviours`,
  `generateTransferObjectTypes`, `generateDefaultTransferObjectTypes`, all `true`).

**What execute does**

1. Registers eight rule classes into a fresh `TransformationRegistry`:
   `NamespaceRules`, `TypeRules`, `DataRules`, `ServiceRules`, `MeasureRules`,
   `ActorRules`, `OperationRules`, and the derived-package `ExpressionTypeRules`.
2. Registers six extension classes into a fresh `ExtensionMethodRegistry`:
   `EsmModelExtensions`, `EsmPackageExtensions`, `EsmNamespaceElementExtensions`,
   `EsmEntityTypeExtensions`, `EsmTransferObjectTypeExtensions`, `EsmTypeExtensions`.
3. Builds a `TransformationContext` over the two `ResourceSet`s with structured IDs
   enabled, source alias `esm`, and element name excluded from the ID — reproducing the
   ETL id shape `(esm/<source-id>)/<rule-suffix>`. The ETL-injected variables become
   context attributes (`stringMaxLength`, `generateActors`, …).
4. Runs `TransformationExecutor` with `etlCompatibilityMode(true)`, so `@Greedy @Lazy`
   rules are activity-based and only fire for elements reached via `equivalent()`.
5. Calls `applyPendingXmiIds(ctx, resource)` — required in sequential mode for the
   structured IDs to survive saving — then `Esm2PsmPostProcessor.execute()` for transfer
   object type inheritance.
6. Returns an `Esm2PsmTransformationTrace`, carrying a Zeta `TransformationTrace` built
   from `ctx.getElementResolutionCache()` only when `createTrace` is set.

**Contracts a caller can violate**

- Registries and context are rebuilt per `execute` call specifically to stop state
  leaking between runs; reusing them defeats that isolation.
- Concurrent use requires each thread to go through the static
  `executeEsm2PsmTransformation` **and** `parallel=false`. With `parallel=true` (the
  default) the Zeta `ElementResolutionCache` races on models containing enumerations —
  the `EnumerationMember` rule calls `ctx.equivalent()` on its parent enumeration, and
  concurrent cache access can surface as `ClassCastException`.

## Parallel rule execution (2026-11-05)
- `effectiveParallel(boolean)` always returns false; `parallel` parameter ignored (debug log when requested).
- Why: parallel path races in Zeta `ElementResolutionCache`; rackinspect lost containment adds (QueryCustomizerType of `SelectableValue` referenced 10× but absent → PSM load "Unresolved reference"; downstream unnamed ASM EReference NPE in asm2rdbms).
- Guard: `Esm2PsmZetaParallelRequestTest`. Same treatment as esm2ui (`Esm2UiZetaTransformation.effectiveParallel`) and judo-tatami-base Zeta stages (`.parallel(false)`). See change: split-etl-artifacts.

## Deterministic output (2026-11-09, JNG-6431)
- Run-to-run PSM reorder came from hash-ordered iteration over model objects (identity hashes differ per JVM process), not threads (`effectiveParallel` is always false). Repeated runs inside one JVM agree, so the guard test forks JVMs.
- `Esm2PsmCanonicalOrder.apply(...)` between `executor.transform` and `applyPendingXmiIds`: lists canonical, so pass-2 positional ids are stable too.
- Pass 2 warns on ids matching `/<Feature>/<index>` (`isPositionalId`); every rule target must call `setElementId`. `getLastPositionalIds()` returns them (empty on Northwind and rackinspect).
- Guard: `Esm2PsmZetaDeterminismTest` (two JVMs → byte-identical PSM; fails without the order: Northwind 5261 / rackinspect 45797 lines). See change: deterministic-zeta-esm2psm
