package hu.blackbelt.judo.tatami.esm.validation;

/*-
 * #%L
 * Judo :: Tatami :: Esm Validation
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
import hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * ESM validation work. ValidationMode ZETA (default) runs in this (Epsilon-free) artifact; EPSILON, DUAL and the
 * Zeta-to-Epsilon fallback delegate to the optional {@link EsmValidationEtlEngine} add-on ({@code judo-tatami-esm-validation-etl}).
 * See change: split-etl-artifacts.
 */
@Slf4j
public class EsmValidationWork extends AbstractTransformationWork {

    @Getter
    @Builder(builderMethodName = "esmValidationWorkParameter")
    public static final class EsmValidationWorkParameter {
        @Builder.Default
        ValidationMode validationMode = ValidationMode.ZETA;
    }

    final EsmValidationWorkParameter workParameter;

    public EsmValidationWork(TransformationContext transformationContext) {
        super(transformationContext);
        this.workParameter = null;
    }

    public EsmValidationWork(TransformationContext transformationContext, EsmValidationWorkParameter workParameter) {
        super(transformationContext);
        this.workParameter = workParameter;
    }

    @Override
    public void execute() throws Exception {
        Optional<EsmModel> esmModel = getTransformationContext().getByClass(EsmModel.class);
        esmModel.orElseThrow(() -> new IllegalArgumentException("ESM Model does not found in transformation context"));

        EsmValidationWorkParameter workParam = this.workParameter != null
                ? this.workParameter
                : getTransformationContext().getByClass(EsmValidationWorkParameter.class)
                        .orElseGet(() -> EsmValidationWorkParameter.esmValidationWorkParameter().build());

        ValidationMode mode = workParam.getValidationMode();

        switch (mode) {
            case EPSILON:
                executeEpsilon(esmModel.get());
                break;
            case ZETA:
                executeZeta(esmModel.get());
                break;
            case DUAL:
                executeDual(esmModel.get());
                break;
            default:
                throw new IllegalArgumentException("Unknown validation mode: " + mode);
        }
    }

    private void executeEpsilon(EsmModel esmModel) throws Exception {
        // EVL lives in the optional judo-tatami-esm-validation-etl add-on (split-etl-artifacts)
        EtlEngineRegistry.require(EsmValidationEtlEngine.class, EsmValidationEtlEngine.ARTIFACT_COORDINATES).validate(esmModel, log);
    }

    private void executeZeta(EsmModel esmModel) throws Exception {
        try {
            EsmValidationZeta.validateEsm(
                    EsmValidationZeta.EsmValidationZetaParameter.esmValidationZetaParameter()
                            .esmModel(esmModel)
                            .log(log)
                            .build()
            );
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta validation not yet implemented, falling back to Epsilon: {}", e.getMessage());
            executeEpsilon(esmModel);
        }
    }

    private void executeDual(EsmModel esmModel) throws Exception {
        // Execute Epsilon first
        log.info("Executing Epsilon ESM validation");
        executeEpsilon(esmModel);

        // Try Zeta for comparison (when available)
        try {
            log.info("Executing Zeta ESM validation for comparison");
            EsmValidationZeta.validateEsm(
                    EsmValidationZeta.EsmValidationZetaParameter.esmValidationZetaParameter()
                            .esmModel(esmModel)
                            .log(log)
                            .build()
            );
            // TODO: Add comparison logic when Zeta is implemented
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta validation not yet implemented for dual mode comparison: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("Zeta validation failed in dual mode: {}", e.getMessage());
        }
    }
}
