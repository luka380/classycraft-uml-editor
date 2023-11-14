package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class AddComponentAction extends AbstractAction {

    public AddComponentAction() {
        Icon icon = Utils.getAndScale("/images/more.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F2, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Add");
        putValue(SHORT_DESCRIPTION, "Add component");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ApplicationFramework.workingAreaView.controller.addAction(e);
    }
}
