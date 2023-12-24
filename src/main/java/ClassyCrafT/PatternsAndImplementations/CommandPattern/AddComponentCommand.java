package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.util.ArrayList;
import java.util.List;

public class AddComponentCommand extends AbstractCommand {
    private final List<DiagramElement> element;

    public AddComponentCommand(DiagramView diagramView, DiagramElement element) {
        super(diagramView);
        this.element = new ArrayList<>();
        this.element.add(element);
    }

    public AddComponentCommand(DiagramView diagramView, List<DiagramElement> element) {
        super(diagramView);
        this.element = element;
    }

    @Override
    public void doCommand() {
        element.forEach(e -> ApplicationFramework.treeModel.getObject().insertNodeInto(e, diagramView.diagram));
    }

    @Override
    public void undoCommand() {
        element.forEach(e -> ApplicationFramework.treeModel.getObject().removeNodeFromParent(e));
    }
}
