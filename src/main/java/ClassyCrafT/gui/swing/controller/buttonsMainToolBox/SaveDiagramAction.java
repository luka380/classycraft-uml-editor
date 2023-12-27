package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.AppCore;
import ClassyCrafT.gui.swing.controller.AbstractCAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class SaveDiagramAction extends AbstractCAction {

    public SaveDiagramAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/save.png"));
        putValue(NAME, "Save diagram");
        putValue(SHORT_DESCRIPTION, "Save diagram");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        AppCore.serializer.saveDiagram();
    }
}
