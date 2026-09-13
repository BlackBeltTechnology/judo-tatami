# AGENTS.md — `judo-tatami-esm2psm/src/main/epsilon/operations/esm/namespace`

Equivalent-resolution operations for ESM namespaces: the primary model/package
mirror plus the two synthetic package trees (generated default transfer objects,
extensions) that the ESM→PSM transformation creates alongside it.

| File | Purpose |
|---|---|
| `_importNamespace.eol` | Entry import of the namespace operation library; imports `namespace.eol` only. `esm/_importAll.eol` loads this file, so a new namespace operation file must be added here to be visible. |
| `namespace.eol` | Resolves namespaces to their three parallel PSM package trees. Exports `@cached` `getPSMEquivalent()` on `ESM!Model`/`ESM!Package` (`CreateModel`, `CreatePackage`), `getPSMGeneratedDefaultTransferObjectNamespaceEquivalent()` and `getPSMExtensionNamespaceEquivalent()` on both types, and `ESM!NamespaceElement.getNamespaceElementFQName()`. Model overloads target root-package rules, package overloads the nested ones. |
