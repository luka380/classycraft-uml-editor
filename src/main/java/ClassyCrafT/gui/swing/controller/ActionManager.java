package ClassyCrafT.gui.swing.controller;

import javax.swing.*;
import java.util.Optional;

public class ActionManager {

    public static <T extends AbstractAction> T getAction(ActionType type){
        switch (type)
        {
            case AboutAction:
                return (T)new AboutAction();
            case ExitAction:
                return (T)new ExitAction();
            case AddComponentAction:
                return (T)new AddComponentAction();
            case RemoveComponentAction:
                return (T)new RemoveComponentAction();
            default:
                return null;
        }
    }

    public enum ActionType{
        AboutAction,
        ExitAction,
        AddComponentAction,
        RemoveComponentAction
    }
}
