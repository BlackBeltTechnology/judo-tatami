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
import hu.blackbelt.judo.meta.measure.support.MeasureModelResourceSupport;
import hu.blackbelt.judo.meta.script.builder.jcl.JclExtractor;
import hu.blackbelt.judo.meta.script.builder.jcl.asm.AsmJclExtractor;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import lombok.Builder;
import lombok.NonNull;
import org.eclipse.emf.ecore.resource.ResourceSet;

public class Asm2Script {

    @Builder(builderMethodName = "asm2ScriptParameter")
    public static final class Asm2ScriptParameter {
        @NonNull
        AsmModel asmModel;

        MeasureModel measureModel;

        @NonNull
        ScriptModel scriptModel;
    }

    public static void executeAsm2Script(Asm2ScriptParameter.Asm2ScriptParameterBuilder builder) {
        executeAsm2Script(builder.build());
    }

    public static void executeAsm2Script(Asm2ScriptParameter parameter) {
        ResourceSet measureResourceSet;
        if (parameter.measureModel == null) {
            measureResourceSet = MeasureModelResourceSupport.createMeasureResourceSet();
        } else  {
            measureResourceSet = parameter.measureModel.getResourceSet();
        }

        JclExtractor jclExtractor = new AsmJclExtractor(parameter.asmModel.getResourceSet(),
                measureResourceSet,
                parameter.scriptModel.getResourceSet());
        jclExtractor.extractScripts();
    }

}


