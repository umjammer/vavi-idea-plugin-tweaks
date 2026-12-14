/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.idea.plugin.tweaks.find;

import java.awt.AWTEvent;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.WindowEvent;
import java.util.Map;
import java.util.WeakHashMap;
import javax.swing.RootPaneContainer;

import com.intellij.find.impl.FindPopupPanel;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.RoamingType;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.DimensionService;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


/**
 * FindPopupSizeKeeper, keeps the size of the "Find in Files" popup the user resized.
 * <p>
 * the platform ({@code FindPopupPanel}) saves the size under {@code find.popup} in the project's workspace
 * ({@code WindowStateService}, which drops entries not updated for 100 days on loading), keyed by the screen configuration,
 * and falls back to {@code window.state.xml} of the ide (also keyed by the screen configuration, and not always carried over
 * to a new ide version). when both miss, the popup opens at its default size and the default is saved on closing.
 * <p>
 * so the size is recorded here when the user resized the popup (not when the platform fitted it to a smaller screen),
 * without an expiry and for all projects, and handed to the platform right before the popup is opened
 * (see {@link FindPopupSizeActionListener}), so the platform's own logic (minimum size, fitting to the screen) still applies.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2026-12-14 nsano initial version <br>
 */
@Service(Service.Level.APP)
@State(name = "VaviTweaksFindPopupSize", storages = @Storage(value = "vaviTweaksFindPopupSize.xml", roamingType = RoamingType.DISABLED))
public final class FindPopupSizeKeeper implements PersistentStateComponent<FindPopupSizeKeeper.SizeState>, Disposable {

    private static final Logger logger = Logger.getInstance(FindPopupSizeKeeper.class);

    /** {@code FindPopupPanel.SERVICE_KEY} */
    static final String DIMENSION_KEY = "find.popup";

    /** persisted form, user space (logical) pixels, 0 for none */
    public static class SizeState {
        public int width;
        public int height;
    }

    private SizeState state = new SizeState();

    /** popup windows being shown → their sizes when opened */
    private final Map<Window, Dimension> openedSizes = new WeakHashMap<>();

    private final AWTEventListener windowListener = this::windowEvent;

    public FindPopupSizeKeeper() {
        if (!ApplicationManager.getApplication().isHeadlessEnvironment()) {
            Toolkit.getDefaultToolkit().addAWTEventListener(windowListener, AWTEvent.WINDOW_EVENT_MASK);
        }
    }

    public static FindPopupSizeKeeper getInstance() {
        return ApplicationManager.getApplication().getService(FindPopupSizeKeeper.class);
    }

    @Override
    public void dispose() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(windowListener);
    }

    @Override
    public SizeState getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull SizeState state) {
        this.state = state;
    }

    /** @return the recorded size, null if none */
    @Nullable Dimension getSize() {
        return state.width > 0 && state.height > 0 ? new Dimension(state.width, state.height) : null;
    }

    /** hands the recorded size to the platform for the project, called on the edt before the popup is opened */
    void seed(@NotNull Project project) {
        Dimension size = getSize();
        if (size == null || project.isDisposed()) return;
        DimensionService service = DimensionService.getInstance();
        Dimension current = service.getSize(DIMENSION_KEY, project);
        if (!size.equals(current)) {
            logger.info("find popup size " + current + " is restored to " + size);
            service.setSize(DIMENSION_KEY, size, project);
        }
    }

    /**
     * @param recorded the size recorded here, null if none
     * @param opened the size of the popup when it was opened, null if unknown
     * @param closed the size of the popup when it was closed
     * @return whether to record the closed size
     */
    static boolean shouldRecord(@Nullable Dimension recorded, @Nullable Dimension opened, @NotNull Dimension closed) {
        if (closed.width <= 0 || closed.height <= 0) return false;
        if (recorded == null) return true; // the first one, likely the platform's remembered size
        if (opened == null) return false;
        return !opened.equals(closed) && !recorded.equals(closed); // resized by the user
    }

    private static boolean isFindPopup(Window window) {
        return window instanceof RootPaneContainer container &&
                UIUtil.findComponentOfType(container.getRootPane(), FindPopupPanel.class) != null;
    }

    private void windowEvent(AWTEvent event) {
        if (!(event.getSource() instanceof Window window)) return;
        switch (event.getID()) {
        case WindowEvent.WINDOW_OPENED -> {
            if (isFindPopup(window)) openedSizes.put(window, window.getSize());
        }
        case WindowEvent.WINDOW_CLOSED -> {
            if (!openedSizes.containsKey(window)) return;
            Dimension opened = openedSizes.remove(window);
            Dimension closed = window.getSize();
            if (shouldRecord(getSize(), opened, closed)) {
                logger.info("find popup size is recorded: " + closed);
                state.width = closed.width;
                state.height = closed.height;
            }
        }
        default -> {}
        }
    }
}
