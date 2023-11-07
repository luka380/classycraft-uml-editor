package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import jdk.jshell.execution.Util;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Date;

public class ExitAction extends AbstractAction {

    public ExitAction(){
        Icon icon = Utils.getAndScale("/images/exit.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Exit");
        putValue(SHORT_DESCRIPTION, "Exit");
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION,"Application is exiting", new Date()));
        System.exit(0);
    }
}
