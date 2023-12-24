package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.AppCore;
import ClassyCrafT.PatternsAndImplementations.CommandPattern.CommandManager;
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

public class RedoAction extends AbstractCAction {

    public RedoAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/redo.png"));
        putValue(NAME, "Redo");
        putValue(SHORT_DESCRIPTION, "Redo");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        DiagramView dw = ((DiagramView)ApplicationFramework.workingAreaView.getProjectView().getTabbedPane().getSelectedComponent());
        if(dw == null)
            return;

        dw.commandManager.doCommand();
        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Redo command executed", new Date()));
    }
}
