package hu.blackbelt.judo.tatami.esm2psm.zeta.extensions;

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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.eclipse.emf.ecore.EObject;

/**
 * Extension methods for ESM NamespaceElement elements.
 * Equivalent to operations/esm/namespace/namespace.eol NamespaceElement operations.
 */
@ExtensionMethod(NamespaceElement.class)
public class EsmNamespaceElementExtensions {

    public EsmNamespaceElementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name of a namespace element.
     * Traverses up the container hierarchy to build the full path.
     * Includes Model name, Package names, and element name.
     *
     * @param self the namespace element
     * @return the fully qualified name (e.g., "model::package1::package2::ElementName")
     */
    @Cached
    public static String getNamespaceElementFQName(NamespaceElement self) {
        StringBuilder fqName = new StringBuilder(self.getName());
        EObject container = self.eContainer();

        while (container != null) {
            if (container instanceof Package) {
                fqName.insert(0, ((Package) container).getName() + "::");
            } else if (container instanceof Model) {
                fqName.insert(0, ((Model) container).getName() + "::");
            }
            container = container.eContainer();
        }

        return fqName.toString();
    }

    /**
     * Get the containing Model for any namespace element.
     *
     * @param self the namespace element
     * @return the containing Model, or null if not found
     */
    @Cached
    public static Model getContainingModel(NamespaceElement self) {
        EObject container = self.eContainer();
        while (container != null) {
            if (container instanceof Model) {
                return (Model) container;
            }
            container = container.eContainer();
        }
        return null;
    }

    /**
     * Get the parent PSM namespace for any namespace element.
     * Works for elements contained in Model or Package.
     *
     * <p>Note: This method is NOT cached because it depends on transformation results
     * which may not be available yet in parallel mode. Caching would cache null
     * results if called before the parent is transformed.</p>
     *
     * @param self the namespace element
     * @param ctx the transformation context
     * @return the parent's PSM namespace equivalent
     */
    public static hu.blackbelt.judo.meta.psm.namespace.Namespace getParentPSMNamespace(
            NamespaceElement self,
            TransformationContext ctx) {
        EObject container = self.eContainer();
        if (container instanceof Model) {
            return EsmModelExtensions.getPSMEquivalent((Model) container, ctx);
        } else if (container instanceof Package) {
            return EsmPackageExtensions.getPSMEquivalent((Package) container, ctx);
        }
        return null;
    }
}
