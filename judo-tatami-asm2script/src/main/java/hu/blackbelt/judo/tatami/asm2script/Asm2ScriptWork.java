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

import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import java.util.Optional;

import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;

import static hu.blackbelt.judo.meta.script.runtime.ScriptModel.buildScriptModel;
import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.executeAsm2Script;

import java.io.File;

@Slf4j
public class Asm2ScriptWork extends AbstractTransformationWork {

    @Getter
    @Builder(builderMethodName = "asm2ScriptWorkParameter")
    public static final class Asm2ScriptWorkParameter {
        @Builder.Default
        TransformationMode transformationMode = TransformationMode.ZETA;
    }

    final Asm2ScriptWorkParameter workParameter;

    public Asm2ScriptWork(TransformationContext transformationContext) {
        super(transformationContext);
        this.workParameter = null;
    }

    public Asm2ScriptWork(TransformationContext transformationContext, Asm2ScriptWorkParameter workParameter) {
        super(transformationContext);
        this.workParameter = workParameter;
    }

    @Override
    public void execute() throws Exception {

        Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
        asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

        Optional<MeasureModel> measureModel = getTransformationContext().getByClass(MeasureModel.class);

        File temporaryDirectory = File.createTempFile(Asm2Script.class.getName(), asmModel.get().getName());
        if (temporaryDirectory.exists()) {
            temporaryDirectory.delete();
        }
        temporaryDirectory.deleteOnExit();
        temporaryDirectory.mkdir();

        ScriptModel
                scriptModel = getTransformationContext().getByClass(ScriptModel.class)
                .orElseGet(() -> buildScriptModel()
                        .name(asmModel.get().getName())
                        .version(asmModel.get().getVersion())
                        .build());
        getTransformationContext().put(scriptModel);

        // Use workParameter from constructor if available, otherwise check context, otherwise use defaults
        Asm2ScriptWorkParameter workParam = this.workParameter != null
                ? this.workParameter
                : getTransformationContext().getByClass(Asm2ScriptWorkParameter.class)
                        .orElseGet(() -> Asm2ScriptWorkParameter.asm2ScriptWorkParameter().build());

        TransformationMode mode = workParam.getTransformationMode();

        // ASM to Script is implemented in Java only (no ETL, no Zeta transformation): every mode runs the same
        // implementation exactly once.
        if (mode == TransformationMode.DUAL) {
            log.debug("ASM to Script has a single (Java) implementation; DUAL mode runs it once, no comparison");
        } else if (mode != TransformationMode.ETL && mode != TransformationMode.ZETA) {
            throw new IllegalArgumentException("Unknown transformation mode: " + mode);
        }
        executeJava(asmModel.get(), measureModel.orElse(null), scriptModel);
    }

    private void executeJava(AsmModel asmModel, MeasureModel measureModel, ScriptModel scriptModel) {
        log.info("Executing ASM to Script (Java implementation)");
        executeAsm2Script(Asm2Script.Asm2ScriptParameter.asm2ScriptParameter()
                .asmModel(asmModel)
                .measureModel(measureModel)
                .scriptModel(scriptModel));
    }
}
