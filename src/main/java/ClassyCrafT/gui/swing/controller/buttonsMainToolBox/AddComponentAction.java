package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class AddComponentAction extends AbstractCAction {

    public AddComponentAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F2, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/more.png"));
        putValue(NAME, "Add");
        putValue(SHORT_DESCRIPTION, "Add component");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ApplicationFramework.workingAreaView.controller.addAction();
    }
}
