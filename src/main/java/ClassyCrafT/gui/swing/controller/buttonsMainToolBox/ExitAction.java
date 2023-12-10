package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.PatternsAndImplementations.Logger.Message;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.controller.Utils;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Date;

public class ExitAction extends AbstractCAction {

    public ExitAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/exit.png"));
        putValue(NAME, "Exit");
        putValue(SHORT_DESCRIPTION, "Exit");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Application is exiting", new Date()));
        System.exit(0);
    }
}
