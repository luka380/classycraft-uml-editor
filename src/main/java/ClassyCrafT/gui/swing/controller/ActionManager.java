package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.controller.buttonsMainToolBox.*;

public class ActionManager {

    private AboutAction aboutAction;
    private ExitAction exitAction;
    private AddComponentAction addComponentAction;
    private RemoveComponentAction removeComponentAction;
    private EditAction editAction;
    private EditCreatorAction editCreatorAction;
    private UndoAction undoAction;
    private RedoAction redoAction;

    public ActionManager() {
        this.aboutAction = new AboutAction();
        this.exitAction = new ExitAction();
        this.addComponentAction = new AddComponentAction();
        this.removeComponentAction = new RemoveComponentAction();
        this.editAction = new EditAction();
        this.editCreatorAction = new EditCreatorAction();
        this.undoAction = new UndoAction();
        this.redoAction = new RedoAction();
    }

    public AbstractCAction getAction(ActionType type) {
        switch (type) {
            case AboutAction:
                return aboutAction;
            case ExitAction:
                return exitAction;
            case AddComponentAction:
                return addComponentAction;
            case RemoveComponentAction:
                return removeComponentAction;
            case EditAction:
                return editAction;
            case EditCreatorAction:
                return editCreatorAction;
            case UndoAction:
                return undoAction;
            case RedoAction:
                return redoAction;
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
        EditCreatorAction,
        UndoAction,
        RedoAction
    }
}