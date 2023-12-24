package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.AppCore;
import ClassyCrafT.PatternsAndImplementations.Logger.Message;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.controller.ActionManager;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.view.DiagramView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Date;

public class UndoAction extends AbstractCAction {

    public UndoAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/undo.png"));
        putValue(NAME, "Undo");
        putValue(SHORT_DESCRIPTION, "Undo");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        DiagramView dw = ((DiagramView)ApplicationFramework.workingAreaView.getProjectView().getTabbedPane().getSelectedComponent());
        if(dw == null)
            return;

        dw.commandManager.undoCommand();
        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Undo command executed", new Date()));
    }
}
