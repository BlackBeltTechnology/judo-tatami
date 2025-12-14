package hu.blackbelt.judo.tatami.common;

/**
 * Defines the execution mode for model validations.
 * 
 * <ul>
 *   <li>{@link #EPSILON} - Execute validation using Epsilon EVL engine only</li>
 *   <li>{@link #ZETA} - Execute validation using Zeta Java engine only</li>
 *   <li>{@link #DUAL} - Execute both engines and compare results for validation</li>
 * </ul>
 */
public enum ValidationMode {
    
    /**
     * Execute validation using Epsilon EVL engine only.
     */
    EPSILON,
    
    /**
     * Execute validation using Zeta Java engine only.
     * This is the default mode.
     */
    ZETA,
    
    /**
     * Execute both engines and compare results for validation.
     * Useful for verifying Zeta implementation correctness during migration.
     */
    DUAL
}
