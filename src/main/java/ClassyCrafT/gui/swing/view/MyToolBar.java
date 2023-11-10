package ClassyCrafT.gui.swing.view;

import ClassyCrafT.gui.swing.controller.ExitAction;
import ClassyCrafT.gui.swing.controller.AboutAction;

import javax.swing.*;

public class MyToolBar extends JToolBar {
    public MyToolBar(){
        super(HORIZONTAL);
        setFloatable(false);

        ExitAction ea = new ExitAction();
        AboutAction info = new AboutAction();
        add(ea);
        add(info);
    }
}
