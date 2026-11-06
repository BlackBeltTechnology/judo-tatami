package hu.blackbelt.judo.tatami.workflow.osgi;

/*-
 * #%L
 * Judo :: Tatami :: Workflow :: OSGi
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name="PSM Transformation Workflow Model Tracker configuration")
public @interface PsmWorkflowDefaultPsmModelTrackerConfiguration {

    @AttributeDefinition
    String transformationContextRegistrationServiceFilter() default "(implementation=default)";

    @AttributeDefinition
    String sqlDialect() default "hsqldb";

    @AttributeDefinition
    boolean ignorePsm2Asm() default false;

    @AttributeDefinition
    boolean ignorePsm2Measure() default false;

    @AttributeDefinition
    boolean ignoreAsm2Expression() default false;

    /**
     * The persisted query model stage is off in Karaf: the models are in memory and the runtime component builds the
     * query model once anyway. Set to {@code false} to run the stage (and dump its artifact with the other models).
     */
    @AttributeDefinition
    boolean ignoreAsm2Query() default true;

    @AttributeDefinition
    boolean ignoreAsm2Rdbms() default false;

    @AttributeDefinition
    boolean ignoreAsm2Script() default false;

    @AttributeDefinition
    boolean ignoreRdbms2Liquibase() default false;

    @AttributeDefinition
    boolean ignoreScript2Operation() default false;

    @AttributeDefinition
    boolean validateModels() default false;

    @AttributeDefinition
    boolean saveCompletedModels() default false;

    @AttributeDefinition
    boolean saveFailedModels() default false;

    @AttributeDefinition
    String outputDirectory() default "";

}
