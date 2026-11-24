package hu.blackbelt.judo.tatami.asm2script;

/*-
 * #%L
 * Judo :: Tatami :: Asm2Script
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

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.model.northwind.Demo;
import org.eclipse.emf.common.notify.Notifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.Psm2AsmParameter.psm2AsmParameter;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.executePsm2AsmTransformation;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.Psm2MeasureParameter.psm2MeasureParameter;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.executePsm2MeasureTransformation;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ASM to Script has one (Java) implementation: every mode runs it once and logs that, with no fake Zeta or ETL
 * fallback line (TP-12, TP-13). See change: yaml-pipeline-adoption-blockers (D8).
 */
public class Asm2ScriptWorkJavaImplementationTest {

    private static final String INFO_LINE = "Executing ASM to Script (Java implementation)";

    private AsmModel asmModel;
    private MeasureModel measureModel;

    /** One captured log event. */
    private static final class Event {
        final Level level;
        final String message;

        Event(Level level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override
        public String toString() {
            return level + " " + message;
        }
    }

    /** Records every event of the {@link Asm2ScriptWork} logger, at DEBUG and above. */
    private static final class Capture implements AutoCloseable {
        final List<Event> events = new CopyOnWriteArrayList<>();
        private final Logger logger = (Logger) LoggerFactory.getLogger(Asm2ScriptWork.class);
        private final Level originalLevel = logger.getLevel();
        private final AppenderBase<ILoggingEvent> appender = new AppenderBase<ILoggingEvent>() {
            @Override
            protected void append(ILoggingEvent event) {
                events.add(new Event(event.getLevel(), event.getFormattedMessage()));
            }
        };

        Capture() {
            logger.setLevel(Level.DEBUG);
            appender.setContext(logger.getLoggerContext());
            appender.start();
            logger.addAppender(appender);
        }

        long count(Level level, String fragment) {
            return events.stream().filter(e -> e.level == level && e.message.contains(fragment)).count();
        }

        List<Event> atLeast(Level level) {
            return events.stream().filter(e -> e.level.isGreaterOrEqual(level)).collect(Collectors.toList());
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
        asmModel = AsmModel.buildAsmModel().build();
        executePsm2AsmTransformation(psm2AsmParameter().psmModel(psmModel).asmModel(asmModel));
        measureModel = MeasureModel.buildMeasureModel().name(asmModel.getName()).build();
        executePsm2MeasureTransformation(psm2MeasureParameter().psmModel(psmModel).measureModel(measureModel));
    }

    private static int countContents(ScriptModel scriptModel) {
        int count = 0;
        for (Iterator<Notifier> it = scriptModel.getResourceSet().getAllContents(); it.hasNext(); it.next()) {
            count++;
        }
        return count;
    }

    private ScriptModel execute(Asm2ScriptWork.Asm2ScriptWorkParameter parameter, Capture capture) {
        final TransformationContext context = new TransformationContext(asmModel.getName());
        context.put(asmModel);
        context.put(measureModel);
        final Asm2ScriptWork work = parameter == null
                ? new Asm2ScriptWork(context)
                : new Asm2ScriptWork(context, parameter);
        final WorkFlow workflow = aNewSequentialFlow().execute(work).build();
        final WorkFlowEngine engine = aNewWorkFlowEngine().build();
        final WorkReport report = engine.run(workflow);
        assertThat(String.valueOf(report.getError()), report.getStatus(), equalTo(WorkStatus.COMPLETED));
        return context.getByClass(ScriptModel.class).orElseThrow(() -> new AssertionError("no script model in the context"));
    }

    private static Asm2ScriptWork.Asm2ScriptWorkParameter mode(TransformationMode mode) {
        return Asm2ScriptWork.Asm2ScriptWorkParameter.asm2ScriptWorkParameter().transformationMode(mode).build();
    }

    /** TP-12: the default mode (ZETA) populates the script model; INFO names the Java implementation; no fallback line. */
    @Test
    void defaultModeRunsJavaImplementationWithoutFallbackLog() {
        try (Capture capture = new Capture()) {
            final ScriptModel scriptModel = execute(null, capture);

            assertThat(countContents(scriptModel), greaterThan(0));
            assertEquals(1, capture.count(Level.INFO, INFO_LINE), capture.events.toString());
            assertTrue(capture.atLeast(Level.WARN).isEmpty(), "unexpected WARN/ERROR: " + capture.atLeast(Level.WARN));
            assertTrue(capture.events.stream().noneMatch(e -> e.message.contains("falling back")), capture.events.toString());
        }
    }

    /** TP-13: ETL and DUAL give the same script model as ZETA; the Java implementation runs once; no comparison WARN. */
    @Test
    void etlAndDualGiveTheSameScriptModelAsZeta() {
        final int zetaCount;
        try (Capture capture = new Capture()) {
            zetaCount = countContents(execute(mode(TransformationMode.ZETA), capture));
            assertEquals(1, capture.count(Level.INFO, INFO_LINE));
        }
        assertThat(zetaCount, greaterThan(0));

        for (TransformationMode mode : new TransformationMode[]{TransformationMode.ETL, TransformationMode.DUAL}) {
            try (Capture capture = new Capture()) {
                final ScriptModel scriptModel = execute(mode(mode), capture);

                assertEquals(zetaCount, countContents(scriptModel), mode.toString());
                assertEquals(1, capture.count(Level.INFO, INFO_LINE), mode + " " + capture.events);
                assertTrue(capture.atLeast(Level.WARN).isEmpty(), mode + " unexpected WARN/ERROR: " + capture.atLeast(Level.WARN));
                assertTrue(capture.events.stream().noneMatch(e -> e.message.contains("Zeta")), mode + " " + capture.events);
                assertEquals(mode == TransformationMode.DUAL ? 1 : 0, capture.count(Level.DEBUG, "single (Java) implementation"), mode.toString());
            }
        }
    }
}
