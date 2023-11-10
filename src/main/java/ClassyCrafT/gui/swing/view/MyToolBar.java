package ClassyCrafT.gui.swing.view;

import ClassyCrafT.gui.swing.controller.ActionManager;
import ClassyCrafT.gui.swing.controller.ExitAction;
import ClassyCrafT.gui.swing.controller.AboutAction;

import javax.swing.*;

public class MyToolBar extends JToolBar {
    public MyToolBar(){
        super(HORIZONTAL);
        setFloatable(false);

        add(ActionManager.getAction(ActionManager.ActionType.ExitAction));
        add(ActionManager.getAction(ActionManager.ActionType.AboutAction));
        add(ActionManager.getAction(ActionManager.ActionType.AddComponentAction));
        add(ActionManager.getAction(ActionManager.ActionType.RemoveComponentAction));
    }
}
