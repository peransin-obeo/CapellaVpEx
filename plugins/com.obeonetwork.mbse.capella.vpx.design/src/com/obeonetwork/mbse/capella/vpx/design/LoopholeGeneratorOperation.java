/* * *
 * Copyright (c) 2013 Obeo.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 * Obeo - initial API and implementation
 * * */
package com.obeonetwork.mbse.capella.vpx.design;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.Path;
import org.eclipse.core.runtime.SubMonitor;
import org.eclipse.emf.codegen.ecore.genmodel.GenModel;
import org.eclipse.emf.codegen.ecore.genmodel.generator.GenBaseGeneratorAdapter;
import org.eclipse.emf.codegen.ecore.genmodel.presentation.GeneratorUIUtil.GeneratorOperation;
import org.eclipse.swt.widgets.Shell;
import org.eclipselabs.emf.loophole.internal.model.GenGapModel;

/**
 * Copy from : (Github) mbarbero/emf-loophole
 * bundles/org.eclipselabs.emf.loophole.ui/src/
 * org/eclipselabs/emf/loophole/ui/internal/model/editor/LoopholeGeneratorOperation
 * <p>
 * To solve compilation issue.
 * </p>
 *
 * @author nperansin
 *
 */
@SuppressWarnings("restriction")
public class LoopholeGeneratorOperation extends GeneratorOperation {

    private GenGapModel genGapModel;
    private List<IProject> genProjets = new ArrayList<>();

    public LoopholeGeneratorOperation(Shell arg0) {
        super(arg0);
    }

    public void setGenGapModel(GenGapModel genGapModel) {
        this.genGapModel = genGapModel;
    }

    private IFolder prepareDirectory(Object[] genArgs, IProgressMonitor monitor)
            throws CoreException {
        GenModel genModel = genGapModel.getGenModel();
        String directory = null;
        boolean clean = false;

        Object projectType = genArgs[2];
        if (GenBaseGeneratorAdapter.MODEL_PROJECT_TYPE.equals(projectType)) {
            clean = genGapModel.isCleanModelDirectory();
            directory = genModel.getModelDirectory();
        } else if (GenBaseGeneratorAdapter.EDIT_PROJECT_TYPE.equals(projectType)) {
            clean = genGapModel.isCleanEditDirectory();
            directory = genModel.getEditDirectory();
        }
        if (directory == null) {
            return null;
        }

        IFolder srcFolder = ResourcesPlugin.getWorkspace().getRoot().getFolder(new Path(directory));
        if (clean && srcFolder.exists()) {
            srcFolder.delete(true, monitor);
        }
        // Specific content
        genProjets.add(srcFolder.getProject());

        return srcFolder;
    }

    @Override
    protected void execute(IProgressMonitor progressMonitor)
            throws CoreException, InvocationTargetException, InterruptedException {
        SubMonitor subMonitor =
            SubMonitor.convert(progressMonitor, 80 + 15 * generatorAndArgumentsList.size());

        genProjets = new ArrayList<>();
        if (genGapModel != null) {
            for (Object[] generatorAndArguments : generatorAndArgumentsList) {
                prepareDirectory(generatorAndArguments, subMonitor.newChild(10));
            }
        }
        super.execute(subMonitor.newChild(80));

        // Refresh containers.
        for (IProject target : genProjets) {
            target.refreshLocal(IResource.DEPTH_INFINITE, subMonitor.newChild(5));
        }
    }

}
