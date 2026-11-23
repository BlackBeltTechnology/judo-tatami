package hu.blackbelt.judo.tatami.expression.esm.validation;

/*-
 * #%L
 * Judo :: Tatami :: Expression Esm Validation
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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ZETA expression-on-ESM validation runs the Java validator on a test classpath without
 * {@code judo-tatami-expression-esm-validation-etl} and logs no fake "falling back to Epsilon" line (TP-33).
 * Northwind ESM with an empty expression model (the ESM adapter does not resolve ASM-derived expressions).
 * See change: yaml-pipeline-adoption-blockers (D8).
 */
class ExpressionValidationOnEsmWorkNoFallbackTest {

    /** Records every event of the root logger (all loggers) at INFO and above while open. */
    private static final class Capture implements AutoCloseable {
        final List<ILoggingEvent> events = new CopyOnWriteArrayList<>();
        private final Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        private final Level originalLevel = root.getLevel();
        private final AppenderBase<ILoggingEvent> appender = new AppenderBase<ILoggingEvent>() {
            @Override
            protected void append(ILoggingEvent event) {
                events.add(event);
            }
        };

        Capture() {
            root.setLevel(Level.INFO);
            appender.setContext(root.getLoggerContext());
            appender.start();
            root.addAppender(appender);
        }

        boolean any(String fragment) {
            return events.stream().anyMatch(e -> e.getFormattedMessage().contains(fragment));
        }

        List<String> warnings() {
            return events.stream().filter(e -> e.getLevel().isGreaterOrEqual(Level.WARN))
                    .map(e -> e.getLevel() + " " + e.getFormattedMessage()).collect(Collectors.toList());
        }

        @Override
        public void close() {
            root.detachAppender(appender);
            root.setLevel(originalLevel);
            appender.stop();
        }
    }

    @Test
    void zetaModeValidatesNorthwindExpressionsWithoutFallbackLog() throws Exception {
        final EsmModel esmModel = NorthwindEsmModel.fullDemo();
        final TransformationContext context = new TransformationContext(esmModel.getName());
        context.put(esmModel);

        context.put(ExpressionModel.buildExpressionModel().name(esmModel.getName()).build());
        context.put(ExpressionValidationOnEsmWork.ExpressionValidationOnEsmWorkParameter.expressionValidationOnEsmWorkParameter()
                .validationMode(ValidationMode.ZETA).build());

        try (Capture capture = new Capture()) {
            // no EtlEngineMissingException: the Java validator runs, nothing asks for the ETL add-on
            assertDoesNotThrow(() -> new ExpressionValidationOnEsmWork(context).execute());

            assertTrue(capture.any("Starting Zeta Expression ESM validation"), capture.events.toString());
            assertTrue(capture.any("Zeta Expression ESM validation completed successfully"), capture.events.toString());
            assertFalse(capture.any("falling back"), capture.events.toString());
            assertFalse(capture.any("Epsilon"), capture.events.toString());
        }
    }
}
