# `equivalentDiscriminated.eol`

Resolves one source element to several PSM targets under distinct discriminator IDs.
Exports `Any.equivalentDiscriminated(transformation, id, discriminator)` and 2-arg form defaulting id to `(esm/<id>)/<transformation>`.
Looks up `__cacheMap` by `<id>/(discriminator/<d>)`, else calls `equivalent(transformation)` plus `ecoreUtil.copy` when that instance already owns another ID.
Throws on undefined self or cached ID mismatch.