package ClassyCrafT.gui.swing.view;

import ClassyCrafT.gui.swing.controller.StateActionManager;

import javax.swing.*;

public class CustomToolBox extends JToolBar {

    public CustomToolBox() {
        super(HORIZONTAL);
        setFloatable(false);

        add(StateActionManager.getAction(StateActionManager.ActionType.AddClass));
        add(StateActionManager.getAction(StateActionManager.ActionType.AddConnection));
        add(StateActionManager.getAction(StateActionManager.ActionType.Edit));
        add(StateActionManager.getAction(StateActionManager.ActionType.Selection));
        add(StateActionManager.getAction(StateActionManager.ActionType.Zoom));
        add(StateActionManager.getAction(StateActionManager.ActionType.Move));
        add(StateActionManager.getAction(StateActionManager.ActionType.Duplicate));
        add(StateActionManager.getAction(StateActionManager.ActionType.Delete));
    }
}
