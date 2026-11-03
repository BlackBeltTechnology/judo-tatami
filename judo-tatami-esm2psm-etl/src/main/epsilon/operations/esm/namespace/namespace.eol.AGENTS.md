# `namespace.eol`

Resolves namespaces to their three parallel PSM package trees.
Exports `@cached` `getPSMEquivalent()` on `ESM!Model`/`ESM!Package` (`CreateModel`, `CreatePackage`), `getPSMGeneratedDefaultTransferObjectNamespaceEquivalent()` and `getPSMExtensionNamespaceEquivalent()` on both types, and `ESM!NamespaceElement.getNamespaceElementFQName()`.
Model overloads target root-package rules, package overloads the nested ones.