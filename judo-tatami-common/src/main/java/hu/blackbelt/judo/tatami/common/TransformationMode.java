package hu.blackbelt.judo.tatami.common;

/**
 * Defines the execution mode for model transformations.
 * 
 * <ul>
 *   <li>{@link #EPSILON} - Execute transformation using Epsilon ETL engine only</li>
 *   <li>{@link #ZETA} - Execute transformation using Zeta Java engine only</li>
 *   <li>{@link #DUAL} - Execute both engines and compare results for validation</li>
 * </ul>
 */
public enum TransformationMode {
    
    /**
     * Execute transformation using Epsilon ETL engine only.
     */
    EPSILON,
    
    /**
     * Execute transformation using Zeta Java engine only.
     * This is the default mode.
     */
    ZETA,
    
    /**
     * Execute both engines and compare results for validation.
     * Useful for verifying Zeta implementation correctness during migration.
     */
    DUAL
}
