package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramView;

public class EditComponentCommand extends AbstractCommand {

    private final InterClass oldComponent;
    private final InterClass newComponent;

    public EditComponentCommand(DiagramView diagramView, InterClass oldComponent, InterClass newComponent) {
        super(diagramView);
        this.oldComponent = oldComponent;
        this.newComponent = newComponent;
    }

    @Override
    public void doCommand() {
        ApplicationFramework.treeModel.getObject().replaceNode(oldComponent, newComponent);
    }

    @Override
    public void undoCommand() {
        ApplicationFramework.treeModel.getObject().replaceNode(newComponent, oldComponent);
    }
}
