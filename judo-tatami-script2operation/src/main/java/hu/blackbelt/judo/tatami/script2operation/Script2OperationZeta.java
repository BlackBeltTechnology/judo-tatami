package hu.blackbelt.judo.tatami.script2operation;

/*-
 * #%L
 * Judo :: Tatami :: Script2Operation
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

import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.core.workflow.work.MetricsCollector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;

/**
 * Zeta-based Script to Operation transformation executor.
 * This class provides a Java-based transformation as an alternative to the existing implementation.
 */
public class Script2OperationZeta {

    private static final Logger log = LoggerFactory.getLogger(Script2OperationZeta.class);

    public static final class Script2OperationZetaParameter {
        ScriptModel scriptModel;
        MetricsCollector metricsCollector;
        Logger log;

        private Script2OperationZetaParameter() {}

        public static Script2OperationZetaParameterBuilder script2OperationZetaParameter() {
            return new Script2OperationZetaParameterBuilder();
        }

        public static class Script2OperationZetaParameterBuilder {
            private final Script2OperationZetaParameter param = new Script2OperationZetaParameter();

            public Script2OperationZetaParameterBuilder scriptModel(ScriptModel scriptModel) {
                param.scriptModel = scriptModel;
                return this;
            }

            public Script2OperationZetaParameterBuilder metricsCollector(MetricsCollector metricsCollector) {
                param.metricsCollector = metricsCollector;
                return this;
            }

            public Script2OperationZetaParameterBuilder log(Logger log) {
                param.log = log;
                return this;
            }

            public Script2OperationZetaParameter build() {
                return param;
            }
        }
    }

    /**
     * Executes the Script to Operation transformation using Zeta framework.
     *
     * @param parameter the transformation parameters
     * @return InputStream containing the generated operation bundle
     * @throws Exception if transformation fails
     */
    public static InputStream executeScript2OperationTransformation(Script2OperationZetaParameter parameter) throws Exception {
        Logger logger = parameter.log != null ? parameter.log : log;
        logger.info("Starting Zeta Script to Operation transformation");
        logger.info("  Script Model: {}", parameter.scriptModel.getName());

        // TODO: Implement actual Zeta transformation when dependencies are available
        throw new UnsupportedOperationException(
            "Zeta Script to Operation transformation not yet implemented. " +
            "Waiting for judo-zeta dependencies to be available."
        );
    }
}
