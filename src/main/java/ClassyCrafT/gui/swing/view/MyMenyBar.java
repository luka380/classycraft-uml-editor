package ClassyCrafT.gui.swing.view;

import ClassyCrafT.gui.swing.controller.ActionManager;

import javax.swing.*;
import java.awt.event.KeyEvent;

public class MyMenyBar extends JMenuBar {

    public MyMenyBar() {
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        fileMenu.add(ActionManager.getAction(ActionManager.ActionType.ExitAction));
        add(fileMenu);

        JMenu info = new JMenu("Info");
        info.setMnemonic(KeyEvent.VK_F);
        info.add(ActionManager.getAction(ActionManager.ActionType.AboutAction));
        add(info);
    }
}
