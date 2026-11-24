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

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.model.northwind.Demo;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.Asm2ScriptParameter.asm2ScriptParameter;
import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.executeAsm2Script;
import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.Psm2AsmParameter.psm2AsmParameter;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.executePsm2AsmTransformation;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.Psm2MeasureParameter.psm2MeasureParameter;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.executePsm2MeasureTransformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Script to Operation has one (Java) implementation: every mode runs it once and logs that, with no fake Zeta or ETL
 * fallback line (TP-14, TP-15). See change: yaml-pipeline-adoption-blockers (D8).
 */
public class Script2OperationWorkJavaImplementationTest {

    private static final String INFO_LINE = "Executing Script to Operation (Java implementation)";

    private ScriptModel scriptModel;
    private String modelName;

    /** Records every event of the {@link Script2OperationWork} logger, at DEBUG and above. */
    private static final class Capture implements AutoCloseable {
        final List<ILoggingEvent> events = new CopyOnWriteArrayList<>();
        private final Logger logger = (Logger) LoggerFactory.getLogger(Script2OperationWork.class);
        private final Level originalLevel = logger.getLevel();
        private final AppenderBase<ILoggingEvent> appender = new AppenderBase<ILoggingEvent>() {
            @Override
            protected void append(ILoggingEvent event) {
                events.add(event);
            }
        };

        Capture() {
            logger.setLevel(Level.DEBUG);
            appender.setContext(logger.getLoggerContext());
            appender.start();
            logger.addAppender(appender);
        }

        long count(Level level, String fragment) {
            return events.stream().filter(e -> e.getLevel() == level && e.getFormattedMessage().contains(fragment)).count();
        }

        List<String> warnings() {
            return events.stream().filter(e -> e.getLevel().isGreaterOrEqual(Level.WARN))
                    .map(e -> e.getLevel() + " " + e.getFormattedMessage()).collect(Collectors.toList());
        }

        boolean any(String fragment) {
            return events.stream().anyMatch(e -> e.getFormattedMessage().contains(fragment));
        }

        @Override
        public void close() {
            logger.detachAppender(appender);
            logger.setLevel(originalLevel);
            appender.stop();
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        final PsmModel psmModel = new Demo().fullDemo();
        final AsmModel asmModel = AsmModel.buildAsmModel().build();
        executePsm2AsmTransformation(psm2AsmParameter().psmModel(psmModel).asmModel(asmModel));
        final MeasureModel measureModel = MeasureModel.buildMeasureModel().name(asmModel.getName()).build();
        executePsm2MeasureTransformation(psm2MeasureParameter().psmModel(psmModel).measureModel(measureModel));
        scriptModel = ScriptModel.buildScriptModel().name(asmModel.getName()).build();
        executeAsm2Script(asm2ScriptParameter().asmModel(asmModel).measureModel(measureModel).scriptModel(scriptModel));
        modelName = asmModel.getName();
    }

    /** Runs the work in {@code mode} ({@code null}: the default mode) and returns the operation bundle stream. */
    private InputStream execute(TransformationMode mode) {
        final TransformationContext context = new TransformationContext(modelName);
        context.put(scriptModel);
        final Script2OperationWork work = mode == null
                ? new Script2OperationWork(context)
                : new Script2OperationWork(context, Script2OperationWork.Script2OperationWorkParameter
                        .script2OperationWorkParameter().transformationMode(mode).build());
        final WorkReport report = aNewWorkFlowEngine().build().run(aNewSequentialFlow().execute(work).build());
        assertEquals(WorkStatus.COMPLETED, report.getStatus(), String.valueOf(report.getError()));
        return Script2OperationWork.getOperationStream(context)
                .orElseThrow(() -> new AssertionError("no operation output in the context"));
    }

    /** TP-14: the default mode (ZETA) produces the operation output; INFO names the Java implementation; no fallback line. */
    @Test
    void defaultModeRunsJavaImplementationWithoutFallbackLog() throws Exception {
        try (Capture capture = new Capture()) {
            try (InputStream bundle = execute(null)) {
                assertNotNull(bundle);
                assertTrue(bundle.read() >= 0, "empty operation bundle");
            }

            assertEquals(1, capture.count(Level.INFO, INFO_LINE), capture.events.toString());
            assertTrue(capture.warnings().isEmpty(), "unexpected WARN/ERROR: " + capture.warnings());
            assertTrue(!capture.any("falling back"), capture.events.toString());
        }
    }

    /** TP-15: DUAL runs the Java implementation once; no Zeta-comparison WARN, a DEBUG line names the single implementation. */
    @Test
    void dualModeRunsJavaImplementationOnce() throws Exception {
        for (TransformationMode mode : new TransformationMode[]{TransformationMode.DUAL, TransformationMode.ETL, TransformationMode.ZETA}) {
            try (Capture capture = new Capture()) {
                try (InputStream bundle = execute(mode)) {
                    assertNotNull(bundle, mode.toString());
                }

                assertEquals(1, capture.count(Level.INFO, INFO_LINE), mode + " " + capture.events);
                assertTrue(capture.warnings().isEmpty(), mode + " unexpected WARN/ERROR: " + capture.warnings());
                assertTrue(!capture.any("Zeta"), mode + " " + capture.events);
                assertTrue(!capture.any("Epsilon"), mode + " " + capture.events);
                assertEquals(mode == TransformationMode.DUAL ? 1 : 0, capture.count(Level.DEBUG, "single (Java) implementation"), mode.toString());
            }
        }
    }
}
