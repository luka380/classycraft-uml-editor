package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Factory.MainFactory;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class SwitchOptionPane {
    private JFrame frame;
    private MainFactory.Type commtype;

    private SwitchOptionPane(List<MainFactory.Type> list) {
        frame = new JFrame();
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        ButtonGroup group = new ButtonGroup();

        for (MainFactory.Type t : list) {
            CustomRadioButton<MainFactory.Type> button = new CustomRadioButton<>(t.name());
            button.setSize(200, 100);
            button.carry = t;

            group.add(button);
            panel.add(button);
        }

        CustomRadioButton<MainFactory.Type> button2 = new CustomRadioButton<>();
        button2.setSize(200, 100);
        button2.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (group.getSelection() == null)
                    return;

                CustomRadioButton<MainFactory.Type> b = (CustomRadioButton<MainFactory.Type>) group.getSelection().getSelectedObjects()[0];
                commtype = b.carry;
                frame.dispose();
            }
        });

        frame.add(panel);

        frame.setSize(500, 500);
        frame.setLayout(null);
        frame.setVisible(true);
    }

    public static MainFactory.Type showSwitch(List<MainFactory.Type> list) {
        SwitchOptionPane pane = new SwitchOptionPane(list);
        return pane.commtype;
    }
}
