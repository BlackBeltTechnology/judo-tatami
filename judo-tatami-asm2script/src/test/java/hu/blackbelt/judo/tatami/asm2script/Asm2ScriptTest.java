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

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.model.northwind.Demo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;

import static hu.blackbelt.judo.meta.script.runtime.ScriptModel.SaveArguments.scriptSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.script.runtime.ScriptModel.buildScriptModel;
import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.Asm2ScriptParameter.asm2ScriptParameter;
import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.executeAsm2Script;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.Psm2AsmParameter.psm2AsmParameter;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.executePsm2AsmTransformation;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.Psm2MeasureParameter.psm2MeasureParameter;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.executePsm2MeasureTransformation;

@Slf4j
public class Asm2ScriptTest {

    public static final String TARGET_TEST_CLASSES = "target/test-classes";
    public static final String NORTHWIND_SCRIPT_MODEL = "northwind-script.model";

    AsmModel asmModel;
    MeasureModel measureModel;
    ScriptModel scriptModel;

    @BeforeEach
    public void setUp() throws Exception {
        final PsmModel psmModel = new Demo().fullDemo();

        // Create empty ASM model
        asmModel = AsmModel.buildAsmModel()
                .build();

        executePsm2AsmTransformation(psm2AsmParameter().psmModel(psmModel).asmModel(asmModel));

        // Create empty Measure model
        measureModel = MeasureModel.buildMeasureModel()
                .name(asmModel.getName())
                .build();

        executePsm2MeasureTransformation(psm2MeasureParameter().psmModel(psmModel).measureModel(measureModel));

        // Create empty Expression model
        scriptModel = buildScriptModel()
                .name(asmModel.getName())
                .build();
    }

    @Test
    public void testExecuteAsm2ExpressionGeneration() throws Exception {
        executeAsm2Script(asm2ScriptParameter()
                .asmModel(asmModel)
                .measureModel(measureModel)
                .scriptModel(scriptModel));

        scriptModel.saveScriptModel(scriptSaveArgumentsBuilder()
                .outputStream(new FileOutputStream(new File(TARGET_TEST_CLASSES, NORTHWIND_SCRIPT_MODEL))));

    }
}
