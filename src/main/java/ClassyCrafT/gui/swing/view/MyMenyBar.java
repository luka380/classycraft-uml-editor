package ClassyCrafT.gui.swing.view;

import ClassyCrafT.gui.swing.controller.AboutUs;
import ClassyCrafT.gui.swing.controller.ActionManager;
import ClassyCrafT.gui.swing.controller.ExitAction;
import ClassyCrafT.gui.swing.controller.AboutAction;

import javax.swing.*;
import java.awt.event.KeyEvent;

public class MyMenyBar extends JMenuBar {

    public MyMenyBar(){
        JMenu fileMenu = new JMenu("CustomFile");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        ExitAction ea = new ExitAction();
        fileMenu.add(ea);
        add(fileMenu);

        JMenu info = new JMenu("Info");
        info.setMnemonic(KeyEvent.VK_F);
        AboutAction ab = ActionManager.getAction(ActionManager.ActionType.AboutAction);
        AboutAction infoaction = new AboutAction();
        info.add(infoaction);
        add(info);
    }

}
