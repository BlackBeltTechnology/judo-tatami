package hu.blackbelt.judo.tatami.asm2script.osgi;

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

import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.asm2script.Asm2Script;
import lombok.extern.slf4j.Slf4j;
import org.osgi.service.component.annotations.Component;

import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.executeAsm2Script;
import static hu.blackbelt.judo.tatami.core.AnsiColor.red;
import static hu.blackbelt.judo.tatami.core.AnsiColor.yellow;

@Component(immediate = true, service = Asm2ScriptTranformationSerivce.class)
@Slf4j
public class Asm2ScriptTranformationSerivce {

    public ScriptModel install(AsmModel asmModel, MeasureModel measureModel) {
        ScriptModel scriptModel = ScriptModel.buildScriptModel()
                .name(asmModel.getName())
                .version(asmModel.getVersion())
                .build();

        StringBuilderLogger logger = new StringBuilderLogger(Slf4jLog.determinateLogLevel(log));

        try {
            executeAsm2Script(Asm2Script.Asm2ScriptParameter.asm2ScriptParameter()
                    .asmModel(asmModel)
                    .measureModel(measureModel)
                    .scriptModel(scriptModel));

            log.info(yellow("{}"), logger.getBuffer());
        } catch (Exception e) {
            log.info(red("{}"), logger.getBuffer());
            throw e;
        }
        return scriptModel;
    }
}
