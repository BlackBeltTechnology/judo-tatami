# AGENTS.md — `judo-tatami-esm2psm/src/main/java/hu/blackbelt/judo/tatami/esm2psm/zeta`

Zeta-side companions of the ESM → PSM rules: the post-transformation fix-up pass and
the rule-name/id-suffix vocabulary shared with the ETL implementation.

| File | Purpose |
|---|---|
| `Esm2PsmPostProcessor.java` | Runs the ETL `post` block's work on the finished PSM model — transfer object type inheritance, behaviour owners, enumeration ordinals. → see `Esm2PsmPostProcessor.java.AGENTS.md` |
| `Esm2PsmTransformationRuleNames.java` | Non-instantiable constant holder mirroring the ETL rule names (`CREATE_MODEL`, `CREATE_ENUMERATION_MEMBER`, `CREATE_MEASURED_TYPE`, …) and the structured-id suffixes the Zeta rules append (`SUFFIX_ENTITY_TYPE`, `SUFFIX_METADATA_SECURITY_TYPE_ISSUER`, `SUFFIX_GETTER_EXPRESSION_FOR_STATIC_DATA`, …). Values are the literal ETL rule names; changing one silently changes generated PSM ids. |
