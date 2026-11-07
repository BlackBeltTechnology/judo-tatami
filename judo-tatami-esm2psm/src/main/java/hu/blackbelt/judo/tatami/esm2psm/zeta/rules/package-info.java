/**
 * Zeta transformation rules for ESM to PSM transformation.
 *
 * <p>This package contains the Java-based transformation rules that convert
 * ESM (Expression/Service Model) elements to PSM (Platform-Specific Model) elements.</p>
 *
 * <p>The rules are organized by domain:</p>
 * <ul>
 *   <li>{@link NamespaceRules} - Model and Package transformations</li>
 *   <li>{@link TypeRules} - Primitive type and Enumeration transformations</li>
 *   <li>{@link DataRules} - Entity, Attribute, and Relation transformations</li>
 *   <li>{@link ServiceRules} - TransferObject, Operation, and Parameter transformations</li>
 *   <li>{@link MeasureRules} - Measure and Unit transformations</li>
 *   <li>{@link ActorRules} - Actor type transformations</li>
 *   <li>{@link ConstraintRules} - Constraint transformations</li>
 * </ul>
 */
package hu.blackbelt.judo.tatami.esm2psm.zeta.rules;
