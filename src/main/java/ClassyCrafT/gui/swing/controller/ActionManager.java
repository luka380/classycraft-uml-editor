package ClassyCrafT.gui.swing.controller;

import java.util.Optional;

public class ActionManager {

    public static <T> T getAction(ActionType type){
        switch (type)
        {
            case AboutAction:
                return (T)new AboutAction();
            case AboutUs:
                return (T)new AboutUs();
            case ExitAction:
                return (T)new ExitAction();
            default:
                return null;
        }
    }

    public enum ActionType{
        AboutAction,
        AboutUs,
        ExitAction
    }
}
