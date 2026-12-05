package org.example.presentation.mockup;

import javax.swing.*;
import java.awt.*;

/** One column of controls. The viewport supplies its width and scrolls its full height. */
final class InspectorPanel extends JPanel implements Scrollable {
    private final GridBagConstraints row = new GridBagConstraints();
    private int controlWidth;

    InspectorPanel() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        row.gridx = 0;
        row.gridy = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(0, 0, 6, 0);
    }

    void addControl(JComponent control) {
        controlWidth = Math.max(controlWidth, control.getPreferredSize().width);
        addRow(control);
    }

    JTextArea addText(String value) {
        JTextArea text = new JTextArea(value);
        text.setFont(UIManager.getFont("Label.font"));
        text.setEditable(false);
        text.setOpaque(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        addRow(text);
        return text;
    }

    private void addRow(JComponent component) {
        add(component, row);
        row.gridy++;
    }

    JScrollPane scrollPane() {
        row.weighty = 1;
        add(Box.createVerticalGlue(), row);
        JScrollPane pane = new JScrollPane(this);
        Insets border = pane.getInsets();
        int chrome = border.left + border.right + pane.getVerticalScrollBar().getPreferredSize().width;
        int minWidth = controlWidth + getInsets().left + getInsets().right + chrome;
        pane.setMinimumSize(new Dimension(minWidth, 0));
        int padding = 3 * getFontMetrics(getFont()).charWidth('M');
        pane.setPreferredSize(new Dimension(minWidth + padding, pane.getPreferredSize().height));
        return pane;
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
    @Override public int getScrollableUnitIncrement(Rectangle visible, int axis, int direction) {
        return getFontMetrics(getFont()).getHeight();
    }
    @Override public int getScrollableBlockIncrement(Rectangle visible, int axis, int direction) {
        return Math.max(1, visible.height - getScrollableUnitIncrement(visible, axis, direction));
    }
}
