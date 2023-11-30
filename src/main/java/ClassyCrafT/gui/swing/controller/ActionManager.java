package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.controller.buttonsMainToolBox.*;

public class ActionManager {

    public static AbstractCAction getAction(ActionType type) {
        switch (type) {
            case AboutAction:
                return new AboutAction();
            case ExitAction:
                return new ExitAction();
            case AddComponentAction:
                return new AddComponentAction();
            case RemoveComponentAction:
                return new RemoveComponentAction();
            case EditAction:
                return new EditAction();
            case EditCreatorAction:
                return new EditCreatorAction();
            default:
                return null;
        }
    }

    public enum ActionType {
        AboutAction,
        ExitAction,
        AddComponentAction,
        RemoveComponentAction,
        EditAction,
        EditCreatorAction
    }
}
