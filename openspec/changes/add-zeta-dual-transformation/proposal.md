# Add Zeta Dual Transformation Mode

## Summary

Introduce Java-based transformations and validations using the Judo Zeta framework alongside existing Epsilon ETL/EVL transformations. This enables dual-mode execution where both transformation engines can run in parallel, with results compared for validation and performance benchmarking.

## Motivation

1. **Performance**: Java transformations are expected to be significantly faster than interpreted Epsilon scripts
2. **Maintainability**: Java code benefits from IDE support, type checking, and standard tooling
3. **Debugging**: Java transformations are easier to debug than Epsilon scripts
4. **Gradual Migration**: Dual mode allows incremental migration while maintaining backward compatibility
5. **Validation**: Running both engines and comparing results ensures correctness during migration

## Scope

### In Scope

1. **Zeta Integration**
   - Add judo-zeta dependency with version property
   - Update judo-tatami-base and judo-tatami-core versions
   - Create common module for shared code

2. **Transformation Migration**
   - Convert ESM to PSM transformation (judo-tatami-esm2psm) to Java/Zeta
   - Convert ASM to Script transformation (judo-tatami-asm2script) to Java/Zeta
   - Convert Script to Operation transformation (judo-tatami-script2operation) to Java/Zeta
   - Handle EOL extension operations as `@ExtensionMethod` classes

3. **Validation Migration**
   - Convert ESM validation to Java/Zeta constraints and critiques
   - Convert Expression ESM validation to Java/Zeta

4. **Dual Mode Testing**
   - Parameterize existing tests to run with both ETL and Zeta
   - Add model comparison utilities
   - Add performance benchmarking tests (10,000 elements)

5. **Configuration**
   - Add workflow parameters for transformation/validation mode selection
   - Default to Zeta mode with override capability
   - Use constants for constraint names

6. **Documentation**
   - Convert AsciiDoc files to Markdown (except pages/ directory)
   - Convert PlantUML diagrams to Mermaid
   - Document all transformation rules in docs/transformation/
   - Update README and existing documentation

### Out of Scope

- Transformations in judo-tatami-base (asm2rdbms, psm2asm, etc.) - separate proposal
- Removing Epsilon support entirely - dual mode maintained
- Changes to metamodels

## Dependencies

### External Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| judo-zeta | 1.0.0.20251207_081454_0779b890_develop | Zeta transformation framework |
| judo-tatami-base | 1.1.6.20251208_092504_0652136e_feature_JNG_6349_AddZetaValidatiob | Base transformations with Zeta support |
| judo-tatami-core | 1.1.4.20251207_225415_d638a064_feature_JNG_6349_AddZetaValidation | Core with Zeta support |

### Internal Dependencies

- Common module must be created first
- Transformation mode infrastructure before individual conversions

## Risks

| Risk | Impact | Mitigation |
|------|--------|------------|
| Semantic differences between ETL and Zeta | High | Dual mode testing, comprehensive comparison |
| Performance regression in edge cases | Medium | Performance tests with large models |
| Breaking existing integrations | High | Maintain backward compatibility, default to Zeta |
| Complex rule inheritance patterns | Medium | Careful mapping of @abstract/@extends patterns |

## Success Criteria

1. All existing tests pass with both ETL and Zeta modes
2. Model output is structurally identical between modes
3. Performance improvement demonstrated with 10,000 element benchmark
4. Documentation is complete and up-to-date
5. No breaking changes to public APIs
