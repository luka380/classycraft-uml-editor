package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.gui.swing.view.DiagramView;

public class DeleteComponentCommand extends AbstractCommand{
    public DeleteComponentCommand(DiagramView diagramView) {
        super(diagramView);
    }

    @Override
    public void doCommand() {

    }

    @Override
    public void undoCommand() {

    }
}
