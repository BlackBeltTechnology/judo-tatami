package hu.blackbelt.judo.tatami.script2operation.osgi;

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
import hu.blackbelt.judo.tatami.script2operation.Script2OperationService;
import hu.blackbelt.judo.tatami.core.AbstractModelTracker;
import lombok.extern.slf4j.Slf4j;
import org.osgi.framework.BundleException;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.*;

@Component(immediate = true, configurationPolicy = ConfigurationPolicy.REQUIRE)
@Slf4j
public class Script2OperationScriptModelTracker extends AbstractModelTracker<ScriptModel> {

    @Reference
    Script2OperationService script2OperationService;

    @Activate
    protected void activate(ComponentContext contextPar) {
        componentContext = contextPar;
        openTracker(contextPar.getBundleContext());
    }

    @Deactivate
    protected void deactivate() {
        closeTracker();
    }

    private ComponentContext componentContext;

    @Override
    public void install(ScriptModel scriptModel) {
        try {
            script2OperationService.install(scriptModel, componentContext.getBundleContext());
        } catch (Exception e) {
            log.error("Could not register Operation Bundle: " + scriptModel.getName(), e);
        }
    }

    @Override
    public void uninstall(ScriptModel scriptModel) {
        try {
            script2OperationService.uninstall(scriptModel);
        } catch (BundleException e) {
            log.error("Could not unregister Operation Bundle: " + scriptModel.getName(), e);
        }
    }

    @Override
    public Class<ScriptModel> getModelClass() {
        return ScriptModel.class;
    }
}
