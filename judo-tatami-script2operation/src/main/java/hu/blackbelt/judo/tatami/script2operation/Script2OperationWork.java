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
import hu.blackbelt.judo.tatami.common.TransformationMode;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import java.util.Optional;

import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;

import static com.google.common.base.Preconditions.checkState;
import static hu.blackbelt.judo.tatami.script2operation.Script2Operation.executeScript2OperationGeneration;

import java.io.InputStream;

@Slf4j
public class Script2OperationWork extends AbstractTransformationWork {

    private static final String OPERATION_OUTPUT = "script2Operation:output";

    @Getter
    @Builder(builderMethodName = "script2OperationWorkParameter")
    public static final class Script2OperationWorkParameter {
        @Builder.Default
        TransformationMode transformationMode = TransformationMode.ZETA;
    }

    final Script2OperationWorkParameter workParameter;

    public Script2OperationWork(TransformationContext transformationContext) {
        super(transformationContext);
        this.workParameter = null;
    }

    public Script2OperationWork(TransformationContext transformationContext, Script2OperationWorkParameter workParameter) {
        super(transformationContext);
        this.workParameter = workParameter;
    }

    public static void putOperationStream(TransformationContext transformationContext, InputStream stream) {
        transformationContext.put(OPERATION_OUTPUT, stream);
    }

    public static Optional<InputStream> getOperationStream(TransformationContext transformationContext) {
        return transformationContext.get(InputStream.class, OPERATION_OUTPUT);
    }

    public static Boolean verifyOperationStream(TransformationContext transformationContext) {
        return transformationContext.transformationContextVerifier.verifyKeyPresent(InputStream.class, OPERATION_OUTPUT);
    }

    @Override
    public void execute() throws Exception {

        Optional<ScriptModel> scriptModel = getTransformationContext().getByClass(ScriptModel.class);
        scriptModel.orElseThrow(() -> new IllegalArgumentException("Script Model does not found in transformation context"));

        Script2OperationWorkParameter workParam = this.workParameter != null
                ? this.workParameter
                : getTransformationContext().getByClass(Script2OperationWorkParameter.class)
                        .orElseGet(() -> Script2OperationWorkParameter.script2OperationWorkParameter().build());

        TransformationMode mode = workParam.getTransformationMode();

        InputStream script2OperationBundle;
        switch (mode) {
            case EPSILON:
                script2OperationBundle = executeEpsilon(scriptModel.get());
                break;
            case ZETA:
                script2OperationBundle = executeZeta(scriptModel.get());
                break;
            case DUAL:
                script2OperationBundle = executeDual(scriptModel.get());
                break;
            default:
                throw new IllegalArgumentException("Unknown transformation mode: " + mode);
        }

        checkState(script2OperationBundle != null, "No InputStream created");
        getTransformationContext().put(OPERATION_OUTPUT, script2OperationBundle);
    }

    private InputStream executeEpsilon(ScriptModel scriptModel) throws Exception {
        return executeScript2OperationGeneration(Script2Operation.Script2OperationParameter
                .script2OperationParameter()
                .scriptModel(scriptModel)
                .metricsCollector(metricsCollector));
    }

    private InputStream executeZeta(ScriptModel scriptModel) throws Exception {
        try {
            return Script2OperationZeta.executeScript2OperationTransformation(
                    Script2OperationZeta.Script2OperationZetaParameter.script2OperationZetaParameter()
                            .scriptModel(scriptModel)
                            .metricsCollector(metricsCollector)
                            .log(log)
                            .build()
            );
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta transformation not yet implemented, falling back to Epsilon: {}", e.getMessage());
            return executeEpsilon(scriptModel);
        }
    }

    private InputStream executeDual(ScriptModel scriptModel) throws Exception {
        // Execute Epsilon first as the primary result
        log.info("Executing Epsilon Script to Operation transformation");
        InputStream epsilonResult = executeEpsilon(scriptModel);
        
        // Try Zeta for comparison (when available)
        try {
            log.info("Executing Zeta Script to Operation transformation for comparison");
            InputStream zetaResult = Script2OperationZeta.executeScript2OperationTransformation(
                    Script2OperationZeta.Script2OperationZetaParameter.script2OperationZetaParameter()
                            .scriptModel(scriptModel)
                            .metricsCollector(metricsCollector)
                            .log(log)
                            .build()
            );
            // TODO: Add comparison logic when Zeta is implemented
            // For now, close the Zeta result and return Epsilon result
            if (zetaResult != null) {
                zetaResult.close();
            }
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta transformation not yet implemented for dual mode comparison: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("Zeta transformation failed in dual mode: {}", e.getMessage());
        }
        
        return epsilonResult;
    }
}
