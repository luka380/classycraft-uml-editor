package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ClassType;

import javax.swing.*;
import java.awt.*;

public class InterClassChooser extends JPanel {

    public ClassType type;

    public InterClassChooser() {
        super();

        JComboBox<ComboItem> comboBox = new JComboBox<>();
        comboBox.setPreferredSize(new Dimension(200, 25));
        comboBox.addItemListener(e -> type = ((ComboItem) e.getItem()).type);

        comboBox.addItem(new ComboItem("Class", ClassType.CLASS));
        comboBox.addItem(new ComboItem("Interface", ClassType.INTERFACE));
        comboBox.addItem(new ComboItem("Enum", ClassType.ENUM));

        comboBox.setSelectedIndex(0);
        add(comboBox);
    }

    private class ComboItem {
        public String text;
        public ClassType type;

        public ComboItem(String text, ClassType type) {
            this.text = text;
            this.type = type;
        }

        @Override
        public String toString() {
            return text;
        }
    }
}
