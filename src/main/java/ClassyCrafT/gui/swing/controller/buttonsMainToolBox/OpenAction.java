package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.AppCore;
import ClassyCrafT.gui.swing.controller.AbstractCAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class OpenAction extends AbstractCAction {
    public OpenAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/open.png"));
        putValue(NAME, "Open diagram file");
        putValue(SHORT_DESCRIPTION, "Open diagram file");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        AppCore.serializer.openProject();
    }
}