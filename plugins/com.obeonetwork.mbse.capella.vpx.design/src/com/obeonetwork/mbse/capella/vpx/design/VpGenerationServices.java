/* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *
 * Copyright (c) 2024 OBEO. All rights reserved.
 *
 * Contributors:
 * Obeo - initial API and implementation
 * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * */
package com.obeonetwork.mbse.capella.vpx.design;

import static com.obeonetwork.mbse.capella.vpx.design.UiAccesses.getShell;
import static com.obeonetwork.mbse.capella.vpx.design.UiAccesses.getShownConsole;
import static com.obeonetwork.mbse.capella.vpx.design.UiAccesses.logToConsole;
import static com.obeonetwork.mbse.capella.vpx.design.UiAccesses.scheduleInUI;
import static com.obeonetwork.mbse.capella.vpx.design.UiAccesses.startLaunchConfiguration;

import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.text.MessageFormat;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.ui.console.IOConsole;
import org.eclipselabs.emf.loophole.internal.model.GenGapModel;

/**
 * Services for Viewpoint extension in EcoreTools.
 *
 * @author nperansin
 */
@SuppressWarnings("restriction") // No GenGapModel API
public class VpGenerationServices {

    private static final String CONSOLE_NAME = "Capella Viewpoint Generation";
    private static final String CONSOLE_ICON =
        "platform:/plugin/org.eclipse.emf.ecoretools.design.ui/icons/full/obj16/EcoreModelFile.gif";

    private static String getCustomLaunchName(EObject anchor) {
        EPackage pkg = VpToolsServices.eAncestor(anchor, EPackage.class);
        return pkg.getName() + " Generation";
    }

    private static String getProjectSegment(EObject anchor) {
        URI modelPath = anchor.eResource().getURI();
        return modelPath.isPlatform()
            ? Path.of(modelPath.path()).getName(1).toString()
            : modelPath.toString();
    }

    /**
     * Generates Viewpoint for Capella model extension.
     *
     * @param anchor
     * @param genModels
     * @return
     */
    public static EObject generateViewpoint(EObject anchor, GenGapModel genModel) {
        IOConsole fb = getShownConsole(CONSOLE_NAME, CONSOLE_ICON); // Feedback

        if (genModel == null) {
            logToConsole(fb, "No GenGapModel in session.");
            return anchor;
        }

        LoopholeGeneratorOperation emfGenOperation = EmfLoopholeGenerations.createOperation(
            getShell(), genModel, EmfLoopholeGenerations.FULL_GENERATION);

        logToConsole(fb, getGenerationMessage(genModel, EmfLoopholeGenerations.FULL_GENERATION));

        scheduleInUI("Viewpoint Model Generation", fb, monitor -> {
            try {
                emfGenOperation.execute(monitor);
            } catch (CoreException e) {
                logToConsole(fb,
                    MessageFormat.format("Generation failed {0}", e.getLocalizedMessage()) + '\n');
                throw new InvocationTargetException(e);
            }
            scheduleInUI("Viewpoint Custom Generation", fb, 2_000/* Ws refresh + build */,
                subMonitor -> startLaunchConfiguration(getCustomLaunchName(anchor),
                    fb, subMonitor));
        });

        return anchor;
    }

    private static String getGenerationMessage(GenGapModel genModel, String[][] generations) {
        String message = "Schedule Viewpoint generation for:\n";
        message += MessageFormat.format(" - {0} : ", getProjectSegment(genModel));
        for (String[] generation : generations) {
            message += MessageFormat.format("[{0}] ", generation[1]);
        }
        return message + '\n';
    }

}
