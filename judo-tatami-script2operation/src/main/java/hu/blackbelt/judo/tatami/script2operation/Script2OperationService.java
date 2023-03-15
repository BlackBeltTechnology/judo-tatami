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

import com.google.common.collect.Maps;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import lombok.extern.slf4j.Slf4j;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleException;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

import java.util.Map;

import static hu.blackbelt.judo.tatami.script2operation.Script2Operation.executeScript2OperationGeneration;

@Component(immediate = true, service = Script2OperationService.class)
@Slf4j
public class Script2OperationService {

    Map<ScriptModel, Bundle> script2OperationBundles = Maps.newHashMap();

    BundleContext bundleContext;

    @Activate
    public void activate(BundleContext bundleContext) {
        this.bundleContext = bundleContext;
    }


    public void install(ScriptModel scriptModel, BundleContext bundleContext) throws Exception {
        try {
            script2OperationBundles.put(scriptModel,
                    bundleContext.installBundle(this.getClass().getName(),
                            executeScript2OperationGeneration(Script2Operation.Script2OperationParameter
                                    .script2OperationParameter().scriptModel(scriptModel))));
        } catch (Exception e) {
            throw e;
        }
        script2OperationBundles.get(scriptModel).start();
    }

    public void uninstall(ScriptModel scriptModel) throws BundleException {
        if (script2OperationBundles.containsKey(scriptModel)) {
            script2OperationBundles.get(scriptModel).uninstall();
        } else {
            log.error("Script model is not installed: " + scriptModel.toString());
        }
    }
}
