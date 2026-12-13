/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.idea.plugin.tweaks.find;

import java.awt.Dimension;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static vavi.idea.plugin.tweaks.find.FindPopupSizeKeeper.shouldRecord;


/**
 * FindPopupSizeKeeperTest.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2026-12-14 nsano initial version <br>
 */
class FindPopupSizeKeeperTest {

    static final Dimension RECORDED = new Dimension(1420, 1703);

    @Test
    void first() {
        assertTrue(shouldRecord(null, new Dimension(648, 532), new Dimension(648, 532)));
        assertTrue(shouldRecord(null, null, new Dimension(1420, 1703)));
    }

    @Test
    void resizedByUser() {
        assertTrue(shouldRecord(RECORDED, RECORDED, new Dimension(1500, 1700)));
        // opened at the default size (the platform missed the seed), then resized
        assertTrue(shouldRecord(RECORDED, new Dimension(648, 532), new Dimension(1300, 1600)));
    }

    @Test
    void notResized() {
        assertFalse(shouldRecord(RECORDED, RECORDED, RECORDED));
        // fitted to a smaller screen by the platform
        assertFalse(shouldRecord(RECORDED, new Dimension(1000, 800), new Dimension(1000, 800)));
        // opened at the default size, not resized
        assertFalse(shouldRecord(RECORDED, new Dimension(648, 532), new Dimension(648, 532)));
        assertFalse(shouldRecord(RECORDED, null, new Dimension(1500, 1700)));
        assertFalse(shouldRecord(null, null, new Dimension(0, 0)));
    }
}
