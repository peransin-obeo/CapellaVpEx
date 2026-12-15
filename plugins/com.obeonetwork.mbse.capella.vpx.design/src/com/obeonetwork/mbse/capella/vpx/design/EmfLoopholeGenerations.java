/* ***************************************************************************** *
 * Copyright (c) 2024 OBEO. All rights reserved.
 *
 * Contributors:
 * Obeo - initial API and implementation
 * ***************************************************************************** */
package com.obeonetwork.mbse.capella.vpx.design;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.codegen.ecore.CodeGenEcorePlugin;
import org.eclipse.emf.codegen.ecore.generator.Generator;
import org.eclipse.emf.codegen.ecore.genmodel.generator.GenBaseGeneratorAdapter;
import org.eclipse.swt.widgets.Shell;
import org.eclipselabs.emf.loophole.internal.generator.GenGapModelUtil;
import org.eclipselabs.emf.loophole.internal.model.GenGapModel;

/**
 * Services for Viewpoint extension in EcoreTools.
 *
 * @author nperansin
 */
@SuppressWarnings("restriction") // No GenGapModel API
public class EmfLoopholeGenerations {

    static final String[][] MODEL_GENERATION = {
        {
            GenBaseGeneratorAdapter.MODEL_PROJECT_TYPE,
            CodeGenEcorePlugin.INSTANCE.getString("_UI_ModelProject_name") //$NON-NLS-1$
        }
    };
    static final String[][] FULL_GENERATION = {
        MODEL_GENERATION[0],
        {
            GenBaseGeneratorAdapter.EDIT_PROJECT_TYPE,
            CodeGenEcorePlugin.INSTANCE.getString("_UI_EditProject_name") //$NON-NLS-1$
        }
    };

    /**
     * Creates a Loophole Gen operation.
     *
     * @param shell
     *     to popup error (may be null, no message)
     * @param genModels
     * @param generationProvider
     *     provide
     * @return
     */
    static LoopholeGeneratorOperation createOperation(
            Shell shell,
            GenGapModel genModel,
            String[][] generation) {
        LoopholeGeneratorOperation result = new LoopholeGeneratorOperation(shell);

        result.setGenGapModel(genModel);

        genModel.reconcile();
        genModel.getGenModel().setCanGenerate(true);

        Generator generator = GenGapModelUtil.createGenerator(genModel);
        generator.requestInitialize();

        for (String[] genType : generation) {
            result.addGeneratorAndArguments(generator, genModel.getGenModel(),
                genType[0], genType[1]);
        }

        return result;
    }

    static List<? extends GenGapModel> filterGenGapModel(Collection<?> values) {
        return values.stream()
            .filter(GenGapModel.class::isInstance)
            .map(GenGapModel.class::cast)
            .collect(Collectors.toList());
    }

}
