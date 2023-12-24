package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.controller.buttonsMainToolBox.*;

public class ActionManager {

    private final AboutAction aboutAction;
    private final ExitAction exitAction;
    private final AddComponentAction addComponentAction;
    private final RemoveComponentAction removeComponentAction;
    private final EditAction editAction;
    private final EditCreatorAction editCreatorAction;
    private final UndoAction undoAction;
    private final RedoAction redoAction;
    private final SaveAction saveAction;
    private final SaveAsAction saveAsAction;
    private final OpenAction openAction;

    public ActionManager() {
        this.aboutAction = new AboutAction();
        this.exitAction = new ExitAction();
        this.addComponentAction = new AddComponentAction();
        this.removeComponentAction = new RemoveComponentAction();
        this.editAction = new EditAction();
        this.editCreatorAction = new EditCreatorAction();
        this.undoAction = new UndoAction();
        this.redoAction = new RedoAction();
        this.saveAction = new SaveAction();
        this.saveAsAction = new SaveAsAction();
        this.openAction = new OpenAction();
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
            case SaveAction:
                return saveAction;
            case SaveAsAction:
                return saveAsAction;
            case OpenAction:
                return openAction;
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
        RedoAction,
        SaveAction,
        SaveAsAction,
        OpenAction
    }
}