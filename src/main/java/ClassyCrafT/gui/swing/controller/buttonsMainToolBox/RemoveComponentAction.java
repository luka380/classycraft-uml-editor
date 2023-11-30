package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class RemoveComponentAction extends AbstractCAction {
    public RemoveComponentAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F1, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/trash.png"));
        putValue(NAME, "Remove");
        putValue(SHORT_DESCRIPTION, "Remove component");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ApplicationFramework.workingAreaView.controller.removeAction();
    }
}
