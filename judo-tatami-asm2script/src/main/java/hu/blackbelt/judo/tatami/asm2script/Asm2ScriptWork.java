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
import hu.blackbelt.judo.tatami.common.TransformationMode;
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

        switch (mode) {
            case EPSILON:
                executeEpsilon(asmModel.get(), measureModel.orElse(null), scriptModel);
                break;
            case ZETA:
                executeZeta(asmModel.get(), measureModel.orElse(null), scriptModel);
                break;
            case DUAL:
                executeDual(asmModel.get(), measureModel.orElse(null), scriptModel);
                break;
            default:
                throw new IllegalArgumentException("Unknown transformation mode: " + mode);
        }
    }

    private void executeEpsilon(AsmModel asmModel, MeasureModel measureModel, ScriptModel scriptModel) {
        executeAsm2Script(Asm2Script.Asm2ScriptParameter.asm2ScriptParameter()
                .asmModel(asmModel)
                .measureModel(measureModel)
                .scriptModel(scriptModel));
    }

    private void executeZeta(AsmModel asmModel, MeasureModel measureModel, ScriptModel scriptModel) {
        try {
            Asm2ScriptZeta.executeAsm2ScriptTransformation(
                    Asm2ScriptZeta.Asm2ScriptZetaParameter.asm2ScriptZetaParameter()
                            .asmModel(asmModel)
                            .measureModel(measureModel)
                            .scriptModel(scriptModel)
                            .log(log)
                            .build()
            );
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta transformation not yet implemented, falling back to Epsilon: {}", e.getMessage());
            executeEpsilon(asmModel, measureModel, scriptModel);
        } catch (Exception e) {
            log.error("Zeta transformation failed, falling back to Epsilon", e);
            executeEpsilon(asmModel, measureModel, scriptModel);
        }
    }

    private void executeDual(AsmModel asmModel, MeasureModel measureModel, ScriptModel scriptModel) {
        // Execute Epsilon first
        log.info("Executing Epsilon ASM to Script transformation");
        executeEpsilon(asmModel, measureModel, scriptModel);
        
        // Try Zeta for comparison (when available)
        try {
            log.info("Executing Zeta ASM to Script transformation for comparison");
            Asm2ScriptZeta.executeAsm2ScriptTransformation(
                    Asm2ScriptZeta.Asm2ScriptZetaParameter.asm2ScriptZetaParameter()
                            .asmModel(asmModel)
                            .measureModel(measureModel)
                            .scriptModel(scriptModel)
                            .log(log)
                            .build()
            );
            // TODO: Add comparison logic when Zeta is implemented
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta transformation not yet implemented for dual mode comparison: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("Zeta transformation failed in dual mode: {}", e.getMessage());
        }
    }
}
