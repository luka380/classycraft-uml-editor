package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.gui.swing.view.DiagramView;

public abstract class AbstractCommand {
    protected final DiagramView diagramView;

    public AbstractCommand(DiagramView diagramView) {
        this.diagramView = diagramView;
    }

    public abstract void doCommand();

    public abstract void undoCommand();
}
