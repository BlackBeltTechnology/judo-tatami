package hu.blackbelt.judo.tatami.esm2psm;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Psm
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
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import org.slf4j.Logger;

/**
 * ETL (Epsilon) ESM to PSM engine, contributed by the optional {@code judo-tatami-esm2psm-etl} add-on.
 * {@link Esm2PsmWork} looks it up via {@link hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry} in ETL mode and
 * for the Zeta-to-ETL fallback only. See change: split-etl-artifacts.
 */
public interface Esm2PsmEtlEngine {

    /** Maven coordinates of the add-on implementing this engine (named in EtlEngineMissingException). */
    String ARTIFACT_COORDINATES = "hu.blackbelt.judo.tatami:judo-tatami-esm2psm-etl";

    /** Runs the ETL transformation with the Work's parameters; {@code log} may be {@code null}. */
    Esm2PsmTransformationTrace execute(EsmModel esmModel, PsmModel psmModel, Logger log,
                                       Esm2PsmWork.Esm2PsmWorkParameter workParameter) throws Exception;
}
