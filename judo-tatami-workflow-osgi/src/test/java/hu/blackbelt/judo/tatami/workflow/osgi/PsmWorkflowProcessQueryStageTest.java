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

import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.meta.query.runtime.QueryModel;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.model.northwind.Demo;
import org.junit.jupiter.api.Test;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.component.ComponentContext;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;

/**
 * TP-48: the in-Karaf {@link PsmWorkflowProcess} builds no query model by default (the component builds it once anyway);
 * the configuration property switches the stage on.
 *
 * <p>The component is activated directly, without a container: its dependencies are plain fields and the configuration
 * is an annotation, instantiated through its declared defaults.</p>
 */
public class PsmWorkflowProcessQueryStageTest {

    /** Registration service that records the contexts it is given. */
    private static final class RecordingRegistrationService implements TransformationContextRegistrationService {
        final List<TransformationContext> registered = new ArrayList<>();

        @Override
        public void registerTransformationContext(final TransformationContext transformationContext, final String sqlDialect) {
            registered.add(transformationContext);
        }

        @Override
        public void unregisterTransformationContext(final TransformationContext transformationContext, final String sqlDialect) {
        }
    }

    /**
     * An instance of the configuration annotation whose members answer their declared defaults, except the overrides.
     */
    private static PsmWorkflowProcessConfiguration configuration(final Map<String, Object> overrides) {
        return (PsmWorkflowProcessConfiguration) Proxy.newProxyInstance(
                PsmWorkflowProcessConfiguration.class.getClassLoader(),
                new Class<?>[]{PsmWorkflowProcessConfiguration.class},
                (proxy, method, args) -> overrides.containsKey(method.getName())
                        ? overrides.get(method.getName())
                        : method.getDefaultValue());
    }

    private static TransformationContext activate(final Map<String, Object> overrides) throws Exception {
        final RecordingRegistrationService registration = new RecordingRegistrationService();
        final PsmWorkflowProcess process = new PsmWorkflowProcess();
        process.transformationContextRegistrationService = registration;
        process.psmModel = new Demo().fullDemo();
        process.activate(null, configuration(overrides));
        assertThat(registration.registered, hasSize(1));
        return registration.registered.get(0);
    }

    @Test
    void defaultConfigurationDisablesTheQueryStage() {
        assertThat(configurationDefault(), equalTo(true));
    }

    private static boolean configurationDefault() {
        return configuration(Map.of()).ignoreAsm2Query();
    }

    @Test
    void trackerConfigurationDisablesTheQueryStageByDefaultToo() throws Exception {
        final Object defaultValue = PsmWorkflowDefaultPsmModelTrackerConfiguration.class
                .getMethod("ignoreAsm2Query").getDefaultValue();
        assertThat(defaultValue, equalTo(true));
    }

    @Test
    void processRunBuildsNoQueryModelByDefault() throws Exception {
        final TransformationContext context = activate(Map.of(
                "enableMetrics", false,
                "ignoreAsm2Script", true,
                "ignoreScript2Operation", true,
                "ignoreAsm2Keycloak", true));

        // the expression stage is on and ran: only the query stage is off
        assertThat(context.getByClass(ExpressionModel.class).isPresent(), equalTo(true));
        assertThat(context.getByClass(QueryModel.class).isPresent(), equalTo(false));
    }

    @Test
    void configurationPropertyTurnsTheQueryStageOn() throws Exception {
        final TransformationContext context = activate(Map.of(
                "enableMetrics", false,
                "ignoreAsm2Query", false,
                "ignoreAsm2Script", true,
                "ignoreScript2Operation", true,
                "ignoreAsm2Keycloak", true));

        assertThat(context.getByClass(QueryModel.class).isPresent(), equalTo(true));
    }

    // ------------------------------------------------------------------------------------------------------------
    // The tracker forwards an explicitly configured flag
    // ------------------------------------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static <T> T proxy(final Class<T> type, final InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    /**
     * The properties the tracker puts into the {@code PsmWorkflowProcess} factory configuration of a PSM model.
     */
    private static Dictionary<String, Object> trackerCreatedConfiguration(final Dictionary<String, Object> trackerProperties) throws Exception {
        final List<Dictionary<String, Object>> updates = new ArrayList<>();
        final Configuration configuration = proxy(Configuration.class, (p, method, args) -> {
            if (method.getName().equals("update")) {
                @SuppressWarnings("unchecked")
                final Dictionary<String, Object> properties = (Dictionary<String, Object>) args[0];
                updates.add(properties);
            }
            return null;
        });
        final ConfigurationAdmin admin = proxy(ConfigurationAdmin.class, (p, method, args) ->
                method.getName().equals("createFactoryConfiguration") ? configuration : null);
        final ComponentContext componentContext = proxy(ComponentContext.class, (p, method, args) ->
                method.getName().equals("getProperties") ? trackerProperties : null);
        final PsmWorkflowDefaultPsmModelTrackerConfiguration trackerConfiguration = proxy(
                PsmWorkflowDefaultPsmModelTrackerConfiguration.class, (p, method, args) -> method.getDefaultValue());

        final PsmWorkflowDefaultPsmModelTracker tracker = new PsmWorkflowDefaultPsmModelTracker();
        tracker.configurationAdmin = admin;
        tracker.componentContext = componentContext;
        tracker.config = trackerConfiguration;
        tracker.install(new Demo().fullDemo());

        assertThat(updates, hasSize(1));
        return updates.get(0);
    }

    @Test
    void trackerForwardsAnExplicitIgnoreAsm2QueryFlag() throws Exception {
        final Dictionary<String, Object> trackerProperties = new Hashtable<>();
        trackerProperties.put("ignoreAsm2Query", "false");

        final Dictionary<String, Object> created = trackerCreatedConfiguration(trackerProperties);

        assertThat(created.get("ignoreAsm2Query"), equalTo(Boolean.FALSE));
    }

    @Test
    void trackerLeavesTheProcessDefaultWhenTheFlagIsNotConfigured() throws Exception {
        final Dictionary<String, Object> created = trackerCreatedConfiguration(new Hashtable<>());

        // not forwarded: the process configuration default (the stage is off) applies
        assertThat(created.get("ignoreAsm2Query"), nullValue());
    }
}
