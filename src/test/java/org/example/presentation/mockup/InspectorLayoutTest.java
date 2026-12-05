package org.example.presentation.mockup;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class InspectorLayoutTest {
    @Test void controlsFitAtStartupAndAtTheNarrowestDividerWithScrolling() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LayoutModel model = new LayoutModel();
            var before = model.guides();
            JSplitPane split = LayoutMockupMain.createSplit(model, new JLabel());
            split.setSize(1250, 700);
            split.doLayout();
            LayoutMockupMain.placeInitialDivider(split);
            JScrollPane pane = (JScrollPane) split.getRightComponent();
            settle(split);
            assertControlsFit(pane);

            split.setSize(760, 300);
            split.doLayout();
            split.setDividerLocation(split.getMaximumDividerLocation());
            settle(split);
            assertControlsFit(pane);
            assertTrue(pane.getVerticalScrollBar().isVisible());
            assertEquals(before, model.guides());
        });
    }

    private static void assertControlsFit(JScrollPane pane) {
        JViewport viewport = pane.getViewport();
        Container form = (Container) viewport.getView();
        assertEquals(viewport.getExtentSize().width, form.getWidth());
        assertFalse(pane.getHorizontalScrollBar().isVisible());
        for (Component row : form.getComponents()) {
            assertTrue(row.getX() >= 0 && row.getX() + row.getWidth() <= form.getWidth());
            if (row instanceof JTextArea text) {
                assertTrue(text.getHeight() >= text.getPreferredSize().height, "Wrapped text clipped");
            } else if (!(row instanceof Box.Filler)) {
                assertTrue(row.getWidth() >= row.getPreferredSize().width,
                        () -> "Narrow row: " + row.getClass().getSimpleName());
            }
        }
    }

    // Without a native window, explicitly lay out the tree again after text wraps.
    private static void settle(Container root) {
        layoutTree(root);
        layoutTree(root);
    }

    private static void layoutTree(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) {
            if (child instanceof Container nested) layoutTree(nested);
        }
    }
}
