package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.AppCore;
import ClassyCrafT.gui.swing.controller.ActionManager;

import java.util.ArrayList;

public class CommandManager {
    private final ArrayList<AbstractCommand> commands = new ArrayList<>();
    public boolean undoBtn = false;
    public boolean redoBtn = false;
    private int currentCommand = 0;

    public void addCommand(AbstractCommand command) {
        while (currentCommand < commands.size())
            commands.remove(currentCommand);
        commands.add(command);
        doCommand();
    }

    public void doCommand() {
        if (currentCommand < commands.size()) {
            commands.get(currentCommand++).doCommand();
            AppCore.actionManager.getAction(ActionManager.ActionType.UndoAction).setEnabled(true);
            undoBtn = true;
        }
        if (currentCommand == commands.size()) {
            AppCore.actionManager.getAction(ActionManager.ActionType.RedoAction).setEnabled(false);
            redoBtn = false;
        }
    }

    public void undoCommand() {
        if (currentCommand > 0) {
            AppCore.actionManager.getAction(ActionManager.ActionType.RedoAction).setEnabled(true);
            commands.get(--currentCommand).undoCommand();
            redoBtn = true;
        }
        if (currentCommand == 0) {
            AppCore.actionManager.getAction(ActionManager.ActionType.UndoAction).setEnabled(false);
            undoBtn = false;
        }
    }
}
