# `AbstractTransformationContextRegistrationService.java`

Base for OSGi publication of workflow output. Exports `activate(BundleContext)`, `registerModel`/`unregisterModel`, `registerTrace`/`unregisterTrace` (props `modelName`, `traceName`), `registerTransformationContext`/`unregisterTransformationContext`, `registerInputStreamAsBundle` (installs + starts the stream, keyed by the stream) and `ungisterInputStream`.
Keeps `serviceRegistrationMap` and `bundleRegistrationMap` concurrent maps keyed by the object itself, so unregister of a never-registered object fails `checkState`.
`activate` must run first or `bundleContext` is null.
Leaves the dialect-aware `registerTransformationContext(ctx, sqlDialect)` pair abstract.