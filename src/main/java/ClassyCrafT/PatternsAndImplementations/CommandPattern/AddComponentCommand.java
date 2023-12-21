package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.gui.swing.controller.buttonsMainToolBox.AddComponentAction;
import ClassyCrafT.gui.swing.view.DiagramView;

public class AddComponentCommand extends AbstractCommand {
    public AddComponentCommand(DiagramView diagramView) {
        super(diagramView);
    }

    @Override
    public void doCommand() {

    }

    @Override
    public void undoCommand() {

    }
}
