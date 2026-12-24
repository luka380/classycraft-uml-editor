package io.github.luka380.classycraft.view.dialog;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

/** Rows of a label and a field below each other. If the window is too small for them, they scroll. */
class FormPanel extends JPanel implements Scrollable {

    private static final int SCROLL_STEP = 20;

    private int row;

    FormPanel() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    FormPanel addRow(String label, JComponent field) {
        JLabel text = new JLabel(label);
        text.setLabelFor(field);
        add(text, constraints(0, 0, 0));
        add(field, constraints(1, 1, 0));
        row++;
        return this;
    }

    /** A component that is as wide as the form and takes the height that is left. */
    FormPanel addWide(JComponent component, double heightShare) {
        GridBagConstraints wide = constraints(0, 1, heightShare);
        wide.gridwidth = 2;
        wide.fill = GridBagConstraints.BOTH;
        add(component, wide);
        row++;
        return this;
    }

    /** Pushes the rows to the top. */
    FormPanel fill() {
        return addWide(new JPanel(null), 1);
    }

    JScrollPane scrolling() {
        JScrollPane pane = new JScrollPane(this, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setBorder(BorderFactory.createEmptyBorder());
        return pane;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return SCROLL_STEP;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return Math.max(SCROLL_STEP, visible.height - SCROLL_STEP);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    /** With enough room, the form fills the window, so that lists can grow. */
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent().getHeight() >= getPreferredSize().height;
    }

    private GridBagConstraints constraints(int column, double weightX, double weightY) {
        return new GridBagConstraints(column, row, 1, 1, weightX, weightY, GridBagConstraints.LINE_START,
                GridBagConstraints.HORIZONTAL, new Insets(3, 4, 3, 4), 0, 0);
    }
}
