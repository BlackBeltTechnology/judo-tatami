package hu.blackbelt.judo.tatami.esm.validation.etl.osgi;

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

import hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry;
import hu.blackbelt.judo.tatami.esm.validation.EsmValidationEtlEngine;
import hu.blackbelt.judo.tatami.esm.validation.etl.EsmValidationEtlEngineImpl;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

/** Registers the EVL {@link EsmValidationEtlEngine} in the {@link EtlEngineRegistry} while this bundle is active. */
@Component(immediate = true, service = EsmValidationEtlEngineComponent.class)
public class EsmValidationEtlEngineComponent {

    private final EsmValidationEtlEngine engine = new EsmValidationEtlEngineImpl();

    @Activate
    public void activate() {
        EtlEngineRegistry.register(EsmValidationEtlEngine.class, engine);
    }

    @Deactivate
    public void deactivate() {
        EtlEngineRegistry.unregister(EsmValidationEtlEngine.class, engine);
    }
}
