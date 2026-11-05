# AGENTS.md — `judo-tatami-script2operation/src/main/java/hu/blackbelt/judo/tatami/script2operation/osgi`

OSGi service tracker tracking ScriptModel registrations to trigger automatic operation bundle installation.

| File | Purpose |
| --- | --- |
| `Script2OperationScriptModelTracker.java` | OSGi declarative services component tracking `ScriptModel` service registrations and delegating bundle creation and lifecycle to `Script2OperationService`. Extends `AbstractModelTracker<ScriptModel>`; exports component lifecycle methods `activate`, `deactivate`, `install`, `uninstall`, and `getModelClass()`. Requires component configuration policy `REQUIRE`. |
