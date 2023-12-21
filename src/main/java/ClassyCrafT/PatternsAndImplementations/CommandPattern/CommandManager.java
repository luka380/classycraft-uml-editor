package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import java.util.ArrayList;
import java.util.List;

public class CommandManager {
    private final List<AbstractCommand> commands;
    private int currentCommand = -1;

    public CommandManager() {
        this.commands = new ArrayList<>();
    }

    public void addCommand(AbstractCommand command){
        commands.add(command);
        currentCommand++;
        doCommand();
    }

    public void doCommand(){
        commands.get(currentCommand).doCommand();
    }

    public void undoCommand(){
        commands.get(currentCommand).undoCommand();
        currentCommand--;
    }
}
