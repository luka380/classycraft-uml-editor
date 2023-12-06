package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.controller.buttonsSideToolBox.*;

public class StateActionManager {

    public static AbstractCAction getAction(StateActionManager.ActionType type) {
        switch (type) {
            case Delete:
                return new DeleteActionState();
            case AddClass:
                return new AddClassActionState();
            case AddContent:
                return new AddContentActionState();
            case Selection:
                return new SelectActionState();
            case AddConnection:
                return new AddConnectionActionState();
            default:
                return null;
        }
    }

    public enum ActionType {
        Delete,
        AddClass,
        AddEnum,
        AddInterface,
        AddContent,
        AddConnection,
        Selection
    }
}
