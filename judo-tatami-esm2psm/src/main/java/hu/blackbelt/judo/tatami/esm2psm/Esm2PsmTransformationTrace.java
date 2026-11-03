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

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TraceEntry;
import hu.blackbelt.judo.tatami.core.TransformationTrace;
import hu.blackbelt.judo.tatami.core.ZetaTraceLoader;
import hu.blackbelt.judo.zeta.transformation.core.ElementResolutionCache;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.URIHandler;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.google.common.base.Preconditions.checkArgument;
import static hu.blackbelt.judo.tatami.util.TransformationTraceExtractor.createTraceModelResource;
import static hu.blackbelt.judo.tatami.util.TransformationTraceExtractor.createTraceModelResourceFromEObjectMap;
import static hu.blackbelt.judo.tatami.util.TransformationTraceExtractor.getTransformationTraceFromEtlExecutionContext;
import static hu.blackbelt.judo.tatami.util.TransformationTraceExtractor.resolveTransformationTraceAsEObjectMap;

@Slf4j
@Builder(builderMethodName = "esm2PsmTransformationTraceBuilder")
public class Esm2PsmTransformationTrace implements TransformationTrace {

    public static final String ESM_2_PSM_URI_POSTFIX = "esm2psm";
    public static final String ESM_2_PSM_TRACE_URI_PREFIX = "esm2psmTrace:";

    @NonNull
    @Getter
    EsmModel esmModel;

    @NonNull
    @Getter
    PsmModel psmModel;

    // ETL trace (null when Zeta used)
    Map<EObject, List<EObject>> trace;

    // Zeta trace (null when ETL used)
    hu.blackbelt.judo.zeta.transformation.core.TransformationTrace zetaTrace;

    @Override
    public List<Class> getSourceModelTypes() {
        return ImmutableList.of(EsmModel.class);
    }

    @Override
    public List<Object> getSourceModels() {
        return ImmutableList.of(esmModel);
    }

    @Override
    public <T> T getSourceModel(Class<T> sourceModelType) {
        return null;
    }

    @Override
    public <T> ResourceSet getSourceResourceSet(Class<T> sourceModelType) {
        if (sourceModelType == EsmModel.class) {
            return esmModel.getResourceSet();
        }
        throw new IllegalArgumentException("Unknown source model type: " + sourceModelType.getName());
    }

    @Override
    public <T> URI getSourceURI(Class<T> sourceModelType) {
        if (sourceModelType == EsmModel.class) {
            return esmModel.getUri();
        }
        throw new IllegalArgumentException("Unknown source model type: " + sourceModelType.getName());
    }

    @Override
    public Class getTargetModelType() {
        return PsmModel.class;
    }

    @Override
    public Object getTargetModel() {
        return psmModel;
    }

    @Override
    public ResourceSet getTargetResourceSet() {
        return psmModel.getResourceSet();
    }

    @Override
    public URI getTargetURI() {
        return psmModel.getUri();
    }

    @Override
    public Class<? extends TransformationTrace> getType() {
        return Esm2PsmTransformationTrace.class;
    }

    @Override
    public String getTransformationTraceName() {
        return "esm2psm";
    }

    @Override
    public String getModelVersion() {
        return esmModel.getVersion();
    }

    @Override
    public Map<EObject, List<EObject>> getTransformationTrace() {
        if (trace != null) {
            return trace;
        }
        if (zetaTrace != null) {
            Map<EObject, List<EObject>> legacyTrace = new java.util.LinkedHashMap<>();
            for (hu.blackbelt.judo.zeta.transformation.core.ElementResolutionCache.TraceEntry entry : zetaTrace.getEntries()) {
                // Zeta records one entry per (source, rule[, discriminator]), so a target can repeat; the legacy
                // source -> targets trace lists it once (EObject equality is identity). See change: split-etl-artifacts.
                java.util.List<EObject> targets = legacyTrace.computeIfAbsent(entry.getSource(), k -> new java.util.ArrayList<>());
                if (!targets.contains(entry.getTarget())) {
                    targets.add(entry.getTarget());
                }
            }
            return legacyTrace;
        }
        return Collections.emptyMap();
    }

    /**
     * Get the Zeta transformation trace.
     * @return the Zeta TransformationTrace, or null if ETL was used
     */
    public hu.blackbelt.judo.zeta.transformation.core.TransformationTrace getZetaTrace() {
        return zetaTrace;
    }

    /**
     * Check if this trace was produced by Zeta transformation.
     * @return true if Zeta trace is available, false if ETL trace
     */
    public boolean isZetaTrace() {
        return zetaTrace != null;
    }

    @Override
    public String getModelName() {
        return esmModel.getName();
    }


    /**
     * Create PSM 2 ESM Trace model {@link Resource} wth isolated {@link ResourceSet}
     *
     * @param uri
     * @param uriHandler
     *
     * @return the trace {@link Resource} with the registered namespace.
     */
    public static Resource createEsm2PsmTraceResource(org.eclipse.emf.common.util.URI uri,
                                                        URIHandler uriHandler) {
        return createTraceModelResource(ESM_2_PSM_URI_POSTFIX, uri, uriHandler);
    }

    /**
     * Resolves PSM 2 ESM Trace model {@link Resource} and resturns the trace {@link EObject } map
     *
     * @param traceResource
     * @param esmModel
     * @param psmModel
     *
     * @return the trace {@link EObject} map between PSM source and ESM target.
     */
    public static Map<EObject, List<EObject>> resolveEsm2PsmTrace(Resource traceResource,
                                                                    EsmModel esmModel,
                                                                    PsmModel psmModel) {
        return resolveEsm2PsmTrace(traceResource.getContents(), esmModel, psmModel);
    }

    /**
     * Resolves PSM 2 ESM trace:Trace model entries returns the trace {@link EObject } map
     *
     * @param trace
     * @param esmModel
     * @param psmModel
     *
     * @return the trace {@link EObject} map between PSM source and ESM target.
     */
    public static Map<EObject, List<EObject>> resolveEsm2PsmTrace(List<EObject> trace,
                                                                    EsmModel esmModel,
                                                                    PsmModel psmModel) {
        return resolveTransformationTraceAsEObjectMap(trace,
                ImmutableList.of(esmModel.getResourceSet(), psmModel.getResourceSet()));
    }

    /**
     * Convert race {@link EObject } map to trace:Trace model entrie.
     *
     * @param trace
     *
     * @return the trace trace:Trace entries
     */
    public static List<EObject> getEsm2PsmTrace(Map<EObject, List<EObject>> trace) {
        return getTransformationTraceFromEtlExecutionContext(ESM_2_PSM_URI_POSTFIX, trace);
    }

    /**
     * Convert race {@link EObject } map to trace:Trace model {@link Resource} with isolated {@link ResourceSet}.
     *
     * @param trace
     * @param modelUri
     * @param uriHandler
     * @return the trace trace:Trace entries
     */
    public static Resource getEsm2PsmTraceResource(Map<EObject, List<EObject>> trace,
                                                     org.eclipse.emf.common.util.URI modelUri,
                                                     URIHandler uriHandler) {
        return createTraceModelResourceFromEObjectMap(trace, ESM_2_PSM_URI_POSTFIX, modelUri, uriHandler);
    }

    /**
     * Convert race {@link EObject } map to trace:Trace model {@link Resource} with isolated {@link ResourceSet}.
     *
     * @param trace
     * @param modelUri
     *
     * @return the trace trace:Trace entries
     */
    public static Resource getEsm2PsmTraceResource(Map<EObject, List<EObject>> trace,
                                                     org.eclipse.emf.common.util.URI modelUri) {
        return createTraceModelResourceFromEObjectMap(trace, ESM_2_PSM_URI_POSTFIX, modelUri, null);
    }

    /**
     * Create transformation trace from models and trace inputstream.
     * @param modelName
     * @param esmModel
     * @param psmModel
     * @param traceModelFile
     * @return
     * @throws IOException
     */
    public static Esm2PsmTransformationTrace fromModelsAndTrace(String modelName,
                                                                  EsmModel esmModel,
                                                                  PsmModel psmModel,
                                                                  File traceModelFile) throws IOException {
        return fromModelsAndTrace(modelName, esmModel, psmModel, new FileInputStream(traceModelFile));
    }

    /**
     * Create transformation trace from models and trace inputstream.
     * @param modelName
     * @param esmModel
     * @param psmModel
     * @param traceModelInputStream
     * @return
     * @throws IOException
     */
    /**
     * Create transformation trace from models and trace inputstream.
     * Automatically detects format: JSON (Zeta) vs XMI (ETL) by peeking at the first non-whitespace byte.
     *
     * @param modelName
     * @param esmModel
     * @param psmModel
     * @param traceModelInputStream
     * @return
     * @throws IOException
     */
    public static Esm2PsmTransformationTrace fromModelsAndTrace(String modelName,
                                                                EsmModel esmModel,
                                                                PsmModel psmModel,
                                                                InputStream traceModelInputStream) throws IOException {

        checkArgument(esmModel.getName().equals(psmModel.getName()), "Model name does not match");

        BufferedInputStream buffered = new BufferedInputStream(traceModelInputStream);
        buffered.mark(1024);

        // Peek at first non-whitespace byte to detect format
        int b;
        do {
            b = buffered.read();
        } while (b != -1 && Character.isWhitespace(b));
        buffered.reset();

        if (b == '{') {
            // JSON format (Zeta trace) — parse and reconstruct ElementResolutionCache
            ZetaTraceLoader loader = new ZetaTraceLoader();
            try {
                List<TraceEntry> entries = loader.loadTrace(buffered,
                        ImmutableList.of(esmModel.getResourceSet(), psmModel.getResourceSet()));
                return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                        .esmModel(esmModel)
                        .psmModel(psmModel)
                        .zetaTrace(rebuildZetaTrace(entries))
                        .build();
            } catch (Exception e) {
                log.warn("Failed to load Zeta JSON trace (some elements may lack stable IDs): {}",
                        e.getMessage());
                return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                        .esmModel(esmModel)
                        .psmModel(psmModel)
                        .build();
            }
        }

        if (b == -1) {
            // Empty stream — no trace data
            return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                    .esmModel(esmModel)
                    .psmModel(psmModel)
                    .build();
        }

        // XMI format - ETL trace (legacy)
        Resource traceResoureLoaded = createEsm2PsmTraceResource(
                URI.createURI(ESM_2_PSM_TRACE_URI_PREFIX + modelName),
                null);

        traceResoureLoaded.load(buffered, ImmutableMap.of());

        return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                .psmModel(psmModel)
                .esmModel(esmModel)
                .trace(resolveEsm2PsmTrace(traceResoureLoaded, esmModel, psmModel)).build();

    }

    private static hu.blackbelt.judo.zeta.transformation.core.TransformationTrace rebuildZetaTrace(
            List<TraceEntry> entries) {
        ElementResolutionCache cache = new ElementResolutionCache(true);
        for (TraceEntry entry : entries) {
            for (EObject source : entry.getSources()) {
                for (EObject target : entry.getTargets()) {
                    if (entry.getDiscriminator() != null) {
                        cache.addDiscriminatedMapping(source, target,
                                entry.getRuleName(), entry.getDiscriminator());
                    } else {
                        cache.addMapping(source, entry.getRuleName(),
                                target, entry.isPrimary());
                    }
                }
            }
        }
        return new hu.blackbelt.judo.zeta.transformation.core.TransformationTrace(cache);
    }

    /**
     * Save trace to the given stream.
     *
     * @param outputStream
     * @return
     * @throws IOException
     */
    /**
     * Save trace to the given stream.
     * For Zeta traces, saves as JSON format. For ETL traces, saves as XMI format.
     *
     * @param outputStream
     * @return the saved resource (null for Zeta traces)
     * @throws IOException
     */
    public Resource save(OutputStream outputStream) throws IOException {
        if (isZetaTrace()) {
            OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
            zetaTrace.saveToJson(writer);
            writer.flush();
            return null;
        }
        if (trace == null) {
            // No trace data — write nothing
            return null;
        }
        Resource traceResoureSaved = getEsm2PsmTraceResource(
                trace,
                URI.createURI(ESM_2_PSM_TRACE_URI_PREFIX + getModelName()));

        traceResoureSaved.save(outputStream, ImmutableMap.of());
        return traceResoureSaved;
    }

    /**
     * Save trace to the given file.
     *
     * @param file
     * @return
     * @throws IOException
     */
    public Resource save(File file) throws IOException {
        return save(new FileOutputStream(file));
    }
}
