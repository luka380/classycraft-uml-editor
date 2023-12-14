package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.controller.buttonsSideToolBox.*;

public class StateActionManager {

    public static AbstractCAction getAction(StateActionManager.ActionType type) {
        switch (type) {
            case Delete:
                return new DeleteActionState();
            case AddClass:
                return new AddClassActionState();
            case Edit:
                return new EditActionState();
            case Selection:
                return new SelectActionState();
            case AddConnection:
                return new AddConnectionActionState();
            case Duplicate:
                return new DuplicateActionState();
            case Move:
                return new MoveActionState();
            case Zoom:
                return new ZoomActionState();
            default:
                return null;
        }
    }

    public enum ActionType {
        Delete,
        AddClass,
        Edit,
        AddConnection,
        Selection,
        Duplicate,
        Move,
        Zoom
    }
}
