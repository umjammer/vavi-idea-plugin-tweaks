/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.idea.plugin.tweaks.find;

import java.util.Set;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.ex.AnActionListener;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;


/**
 * FindPopupSizeActionListener, hands the size kept by {@link FindPopupSizeKeeper} to the platform
 * right before the "Find in Files" (or "Replace in Files") popup is opened.
 * <p>
 * the service is also instantiated here, which starts recording sizes of the popup.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2026-12-14 nsano initial version <br>
 */
public class FindPopupSizeActionListener implements AnActionListener {

    /** actions which open {@code FindPopupPanel} */
    static final Set<String> ACTION_IDS = Set.of("FindInPath", "ReplaceInPath");

    @Override
    public void beforeActionPerformed(@NotNull AnAction action, @NotNull AnActionEvent event) {
        String id = ActionManager.getInstance().getId(action);
        if (id == null || !ACTION_IDS.contains(id)) return;
        Project project = event.getProject();
        if (project == null) return;
        FindPopupSizeKeeper.getInstance().seed(project);
    }
}
