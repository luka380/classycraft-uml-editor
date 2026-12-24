package io.github.luka380.classycraft.view.dialog;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Rows of a label and a field below each other. */
class FormPanel extends JPanel {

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

    private GridBagConstraints constraints(int column, double weightX, double weightY) {
        return new GridBagConstraints(column, row, 1, 1, weightX, weightY, GridBagConstraints.LINE_START,
                GridBagConstraints.HORIZONTAL, new Insets(3, 4, 3, 4), 0, 0);
    }
}
