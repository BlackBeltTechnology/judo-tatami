package hu.blackbelt.judo.tatami.esm2psm.zeta;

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

import hu.blackbelt.judo.zeta.transformation.core.ElementResolutionCache;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.deferred.DeferredEObject;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMIResource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Puts every multi-valued containment list of the transformed PSM model into a canonical, run-independent order.
 *
 * <p>Zeta rules run in parallel and append their targets to shared containment lists in completion order, so
 * without this step the PSM element order (and every containment-position-derived XMI id) differs from run to
 * run. The canonical order keys, in priority order, are:</p>
 * <ol>
 *   <li>the document-order position of the element's ESM source element — keeps the modeled order of
 *       order-significant lists (enumeration members, query orderings, attributes, parameters). The source comes
 *       from the transformation trace, or — for elements a rule creates inline with {@code ctx.create} — from the
 *       first {@code (esm/<source-id>)} segment of the element's rule-based XMI id. Elements with neither sort after
 *       the others;</li>
 *   <li>the element's rule-based XMI id (pending or committed) — separates several targets of one source;</li>
 *   <li>the element's {@code name}, then its EClass name — final tie-breakers.</li>
 * </ol>
 * <p>The sort is stable and moves elements in place (no detach/re-attach). It must run after the main rule pass
 * and before XMI ids are applied, so that the ids derived from containment positions are stable too.</p>
 */
@Slf4j
public final class Esm2PsmCanonicalOrder {

    private static final int UNTRACED = Integer.MAX_VALUE;

    private static final Pattern ESM_ID = Pattern.compile("\\(esm/([^)]+)\\)");

    private final Map<EObject, Integer> sourcePositionByTarget = new IdentityHashMap<>();
    private final Map<String, Integer> sourcePositionById = new HashMap<>();
    private final TransformationContext ctx;
    private final XMIResource targetXmiResource;

    private Esm2PsmCanonicalOrder(TransformationContext ctx, Resource target) {
        this.ctx = ctx;
        this.targetXmiResource = target instanceof XMIResource xmi ? xmi : null;
    }

    /**
     * Sorts every multi-valued containment list in {@code target}.
     *
     * @param ctx      context of the finished main rule pass (trace mappings, pending ids)
     * @param sources  all ESM elements in document order — pass the list the transformation already collected:
     *                 traversing the ESM model again is not safe while other pipeline steps (esm2ui) read it,
     *                 because the first read of some ESM features lazily allocates EMF object storage
     * @param target   PSM resource
     * @return number of lists whose order changed
     */
    public static int apply(TransformationContext ctx, Collection<? extends EObject> sources, Resource target) {
        if (target == null) {
            return 0;
        }
        Esm2PsmCanonicalOrder order = new Esm2PsmCanonicalOrder(ctx, target);
        order.indexSources(sources);
        return order.sortAll(target);
    }

    private void indexSources(Collection<? extends EObject> sources) {
        Map<EObject, Integer> sourcePosition = new IdentityHashMap<>();
        int position = 0;
        for (EObject source : sources) {
            sourcePosition.put(source, position);
            if (source.eResource() instanceof XMIResource xmi) {
                String id = xmi.getID(source);
                if (id != null) {
                    sourcePositionById.putIfAbsent(id, position);
                }
            }
            position++;
        }
        for (ElementResolutionCache.TraceEntry entry : ctx.getElementResolutionCache().getAllMappings()) {
            if (entry.getSource() == null || entry.getTarget() == null) {
                continue;
            }
            Integer sourceIndex = sourcePosition.get(DeferredEObject.unwrap(entry.getSource()));
            if (sourceIndex != null) {
                // A target produced from several sources keeps its earliest source position.
                sourcePositionByTarget.merge(DeferredEObject.unwrap(entry.getTarget()), sourceIndex, Math::min);
            }
        }
    }

    private int sortAll(Resource target) {
        // Collect first: sorting moves elements, which must not disturb the iteration.
        List<EList<EObject>> lists = new ArrayList<>();
        TreeIterator<EObject> contents = target.getAllContents();
        while (contents.hasNext()) {
            EObject element = contents.next();
            for (EReference containment : element.eClass().getEAllContainments()) {
                if (!containment.isMany() || containment.isDerived() || !containment.isChangeable()) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                EList<EObject> list = (EList<EObject>) element.eGet(containment);
                if (list.size() > 1) {
                    lists.add(list);
                }
            }
        }

        Comparator<EObject> canonical = Comparator
                .comparingInt(this::sourcePositionOf)
                .thenComparing(this::idOf)
                .thenComparing(Esm2PsmCanonicalOrder::nameOf)
                .thenComparing(e -> e.eClass().getName());

        int changed = 0;
        for (EList<EObject> list : lists) {
            List<EObject> before = new ArrayList<>(list);
            ECollections.sort(list, canonical);
            if (!before.equals(list)) {
                changed++;
            }
        }
        log.debug("Canonical PSM order: {} containment lists checked, {} reordered", lists.size(), changed);
        return changed;
    }

    private int sourcePositionOf(EObject element) {
        Integer traced = sourcePositionByTarget.get(element);
        if (traced != null) {
            return traced;
        }
        Matcher esmId = ESM_ID.matcher(idOf(element));
        if (esmId.find()) {
            Integer byId = sourcePositionById.get(esmId.group(1));
            if (byId != null) {
                return byId;
            }
        }
        return UNTRACED;
    }

    private String idOf(EObject element) {
        String id = ctx.getPendingXmiId(element);
        if (id == null && targetXmiResource != null) {
            id = targetXmiResource.getID(element);
        }
        return id == null ? "" : id;
    }

    private static String nameOf(EObject element) {
        EStructuralFeature name = element.eClass().getEStructuralFeature("name");
        Object value = name == null ? null : element.eGet(name);
        return value instanceof String s ? s : "";
    }
}
