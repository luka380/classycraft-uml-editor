package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;

import javax.swing.*;
import java.util.Date;

public class ActionManager {

    public static <T extends AbstractAction> T getAction(ActionType type) {
        try {
            switch (type) {
                case AboutAction:
                    return (T) new AboutAction();
                case ExitAction:
                    return (T) new ExitAction();
                case AddComponentAction:
                    return (T) new AddComponentAction();
                case RemoveComponentAction:
                    return (T) new RemoveComponentAction();
                case EditAction:
                    return (T) new EditAction();
                case EditCreatorAction:
                    return (T) new EditCreatorAction();
                default:
                    return null;
            }
        } catch (Exception e) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Kastovanje nije moguce", new Date()));
        }
        return null;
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
