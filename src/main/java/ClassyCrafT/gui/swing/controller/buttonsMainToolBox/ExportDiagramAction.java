package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.AppCore;
import ClassyCrafT.gui.swing.controller.AbstractCAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class ExportDiagramAction extends AbstractCAction {
    public ExportDiagramAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/export.png"));
        putValue(NAME, "Export diagram as PNG");
        putValue(SHORT_DESCRIPTION, "Export diagram as PNG");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        AppCore.serializer.exportDiagram();
    }
}
