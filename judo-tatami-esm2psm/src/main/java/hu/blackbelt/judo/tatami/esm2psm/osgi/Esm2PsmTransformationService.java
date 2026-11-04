package hu.blackbelt.judo.tatami.esm2psm.osgi;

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

import com.google.common.collect.Maps;
import org.slf4j.Logger;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationTrace;
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmTransformationTrace;
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

import java.util.Hashtable;
import java.util.Map;

import static hu.blackbelt.judo.tatami.core.AnsiColor.red;

@Component(immediate = true, service = Esm2PsmTransformationService.class)
@Slf4j
public class Esm2PsmTransformationService {

    Map<EsmModel, ServiceRegistration<TransformationTrace>> esm2PsmTransformationTraceRegistration = Maps.newHashMap();

    BundleContext bundleContext;

    @Activate
    public void activate(BundleContext bundleContext) {
        this.bundleContext = bundleContext;
    }

    public PsmModel install(EsmModel esmModel) throws Exception {
        PsmModel psmModel = PsmModel.buildPsmModel()
                .build();

        // Delegates to Esm2PsmWork: Zeta by default; ETL needs the judo-tatami-esm2psm-etl bundle.
        // See change: split-etl-artifacts.
        TransformationContext context = new TransformationContext(esmModel.getName());
        context.put(esmModel);
        context.put(psmModel);
        context.put(Logger.class, log);
        try {
            new Esm2PsmWork(context).execute();
        } catch (Exception e) {
            log.error(red("ESM to PSM transformation failed for model {}"), esmModel.getName(), e);
            throw e;
        }
        context.getByClass(Esm2PsmTransformationTrace.class).ifPresent(transformationTrace ->
                esm2PsmTransformationTraceRegistration.put(esmModel,
                        bundleContext.registerService(TransformationTrace.class, transformationTrace, new Hashtable<>())));
        return psmModel;
    }


    public void uninstall(EsmModel esmModel) {
        if (esm2PsmTransformationTraceRegistration.containsKey(esmModel)) {
            esm2PsmTransformationTraceRegistration.get(esmModel).unregister();
        } else {
            log.error("PSM model is not installed: " + esmModel.toString());
        }
    }

}
