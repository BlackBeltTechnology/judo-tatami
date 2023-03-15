package hu.blackbelt.judo.tatami.workflow.osgi;

/*-
 * #%L
 * Judo :: Tatami :: Workflow :: OSGi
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
import hu.blackbelt.judo.tatami.core.AnsiColor;
import hu.blackbelt.judo.tatami.core.TransformationTrace;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleException;
import org.osgi.framework.ServiceRegistration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.Map;

import static com.google.common.base.Preconditions.checkState;
import static hu.blackbelt.judo.tatami.core.AnsiColor.yellow;

/**
 * This class add abstract methods to handle the OSGi lifecycle of transformed models / traces / bundles
 */
@Slf4j
public abstract class AbstractTransformationContextRegistrationService implements TransformationContextRegistrationService {

    Map<Object, ServiceRegistration> serviceRegistrationMap = Maps.newConcurrentMap();
    Map<Object, Bundle> bundleRegistrationMap = Maps.newConcurrentMap();

    BundleContext bundleContext;

    public void activate(BundleContext bundleContext) {
        this.bundleContext = bundleContext;
    }

    public <T> void registerModel(T o, Dictionary<String, ?> props) {
        log.info(yellow("Registering model: {}"), o);
        ServiceRegistration<?> modelServiceRegistration =
                bundleContext.registerService((Class<T>) o.getClass(), o, props);
        serviceRegistrationMap.put(o, modelServiceRegistration);
    }

    public <T> void unregisterModel(T o) {
        log.info(yellow("Unregistering model: {}"), o);
        checkState(serviceRegistrationMap.containsKey(o), "The model is not registered");
        serviceRegistrationMap.get(o).unregister();
    }

    public void registerTrace(TransformationTrace trace) {
        log.info(yellow("Registering trace model: {}"), trace);
        Dictionary<String, Object> props = new Hashtable<>();
        props.put("modelName", trace.getModelName());
        props.put("traceName", trace.getTransformationTraceName());
        ServiceRegistration<?> modelServiceRegistration =
                bundleContext.registerService(TransformationTrace.class, trace, props);
        serviceRegistrationMap.put(trace, modelServiceRegistration);
    }

    public void unregisterTrace(TransformationTrace trace) {
        log.info(yellow("Unregistering trace model: {}"), trace);
        checkState(serviceRegistrationMap.containsKey(trace), "The trace model is not registered");
        serviceRegistrationMap.get(trace).unregister();
    }

    public void registerTransformationContext(TransformationContext o, Dictionary<String, ?> props) {
        log.info(yellow("Registering transformation context: {}"), o);
        ServiceRegistration<?> modelServiceRegistration =
                bundleContext.registerService(TransformationContext.class, o, props);
        serviceRegistrationMap.put(o, modelServiceRegistration);
    }

    public void unregisterTransformationContext(TransformationContext o) {
        log.info(yellow("Unregistering model: {}"), o);
        checkState(serviceRegistrationMap.containsKey(o), "The transformation context is not registered");
        serviceRegistrationMap.get(o).unregister();
    }

    public void registerInputStreamAsBundle(InputStream is) throws BundleException, IOException {
        log.info(yellow("Installing stream as bundle: {}") , is.toString()+ " - " + is.available());
        Bundle installedBundle = bundleContext.installBundle(this.getClass().getName() + is.toString(), is);
        installedBundle.start();
        bundleRegistrationMap.put(is, installedBundle);
    }

    public void ungisterInputStream(InputStream is) throws BundleException {
        log.info(yellow("Unregistering trace model: {}"), is);
        checkState(bundleRegistrationMap.containsKey(is), "The input stream is not registered");
        bundleRegistrationMap.get(is).uninstall();
    }

    @Override
    public abstract void registerTransformationContext(TransformationContext transformationContext, String sqlDialect);

    @Override
    public abstract void unregisterTransformationContext(TransformationContext transformationContext, String sqlDialect);
}
