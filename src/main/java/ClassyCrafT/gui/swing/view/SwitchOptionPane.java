package ClassyCrafT.gui.swing.view;

import ClassyCrafT.PatternsAndImplementations.Factory.MainFactory;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SwitchOptionPane extends JPanel {
    public MainFactory.Type commtype;

    public SwitchOptionPane(List<MainFactory.Type> list) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(200, 100));
        ButtonGroup group = new ButtonGroup();

        for (MainFactory.Type t : list) {
            CustomRadioButton<MainFactory.Type> button = new CustomRadioButton<>(t.name());
            button.setSize(100, 50);
            button.setCarry(t);

            button.addActionListener((p) -> commtype = button.getCarry());
            button.setAlignmentX(Component.CENTER_ALIGNMENT);

            group.add(button);
            add(Box.createHorizontalGlue());
            add(button);
        }
    }
}

