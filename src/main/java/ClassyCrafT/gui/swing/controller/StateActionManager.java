package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.controller.buttonsSideToolBox.AddClassActionState;
import ClassyCrafT.gui.swing.controller.buttonsSideToolBox.AddContentActionState;
import ClassyCrafT.gui.swing.controller.buttonsSideToolBox.DeleteActionState;
import ClassyCrafT.gui.swing.controller.buttonsSideToolBox.SelectActionState;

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
        Selection
    }
}
