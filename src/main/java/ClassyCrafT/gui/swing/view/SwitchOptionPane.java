package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.CustomComponents.CustomRadioButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Enumeration;
import java.util.List;
import java.util.function.Consumer;

public class SwitchOptionPane extends JDialog {

    private static JFrame parent;
    private JFrame frame;
    private MainFactory.Type commtype = null;

    private SwitchOptionPane(List<MainFactory.Type> list, CTreeItem mainParent, Consumer<Pair<MainFactory.Type, CTreeItem>> ttrr) {
        frame = new JFrame();
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                parent.setEnabled(false);
            }

            @Override
            public void windowClosed(WindowEvent e) {
                parent.toFront();
                parent.setEnabled(true);
            }

            @Override
            public void windowClosing(WindowEvent e) {
                parent.toFront();
                parent.setEnabled(true);
            }
        });
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(200, 200));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        ButtonGroup group = new ButtonGroup();

        for (MainFactory.Type t : list) {
            CustomRadioButton<MainFactory.Type> button = new CustomRadioButton<>(t.name());
            button.setSize(100, 50);
            button.setCarry(t);

            group.add(button);
            panel.add(button);
        }

        JButton button2 = new JButton("Confirm selection");
        button2.setSize(100, 50);
        button2.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (group.getSelection() == null)
                    return;

                Enumeration<AbstractButton> buttons = group.getElements();
                while (buttons.hasMoreElements()) {
                    AbstractButton button = buttons.nextElement();

                    if (button.isSelected()) {
                        commtype = ((CustomRadioButton<MainFactory.Type>) button).getCarry();
                    }
                }
                ttrr.accept(new Pair<>(commtype, mainParent));
                frame.dispose();
            }
        });

        panel.add(button2);

        frame.add(panel, BorderLayout.CENTER);
        frame.setSize(200, 200);
        frame.setVisible(true);
    }

    public static void showSwitch(List<MainFactory.Type> list, JFrame parent1, CTreeItem mainParent, Consumer<Pair<MainFactory.Type, CTreeItem>> t) {
        parent = parent1;
        SwitchOptionPane pane = new SwitchOptionPane(list, mainParent, t);
    }
}
