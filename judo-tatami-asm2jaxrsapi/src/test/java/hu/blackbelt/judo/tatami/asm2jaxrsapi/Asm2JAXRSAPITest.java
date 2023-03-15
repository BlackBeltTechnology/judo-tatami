package hu.blackbelt.judo.tatami.asm2jaxrsapi;

/*-
 * #%L
 * Judo :: Tatami :: Asm2JAXRSApi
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

import com.google.common.io.ByteStreams;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.model.northwind.Demo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;

import static hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPI.Asm2JAXRSAPIParameters.asm2JAXRSAPIParameter;
import static hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPI.executeAsm2JAXRSAPIGeneration;
import static hu.blackbelt.judo.tatami.psm2asm.Psm2Asm.Psm2AsmParameter.psm2AsmParameter;
import static hu.blackbelt.judo.tatami.psm2asm.Psm2Asm.executePsm2AsmTransformation;

@Slf4j
public class Asm2JAXRSAPITest {

    public static final String TARGET_TEST_CLASSES = "target/test-classes";

    AsmModel asmModel;

    @BeforeEach
    public void setUp() throws Exception {
        PsmModel psmModel = new Demo().fullDemo();

        // Create empty RDBMS model
        asmModel = AsmModel.buildAsmModel()
                .build();

        executePsm2AsmTransformation(psm2AsmParameter()
                .psmModel(psmModel)
                .asmModel(asmModel));
    }

    @Test
    public void testExecuteAsm2JAXRSAPIGeneration() throws Exception {
        try (OutputStream bundleOutputStream =
                     new FileOutputStream(new File(TARGET_TEST_CLASSES, asmModel.getName() + "-rest.jar"))) {
            ByteStreams.copy(
                    executeAsm2JAXRSAPIGeneration(asm2JAXRSAPIParameter()
                            .asmModel(asmModel)
                            .sourceCodeOutputDir(new File(TARGET_TEST_CLASSES, "generated/java"))),
                    bundleOutputStream
            );
        }
    }

}
