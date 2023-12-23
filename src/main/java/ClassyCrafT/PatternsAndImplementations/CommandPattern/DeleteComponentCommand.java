package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.util.List;

public class DeleteComponentCommand extends AbstractCommand {
    private final List<DiagramElement> elementsForRemoval;

    public DeleteComponentCommand(DiagramView diagramView, List<DiagramElement> elementsForRemoval) {
        super(diagramView);
        this.elementsForRemoval = elementsForRemoval;
    }

    @Override
    public void doCommand() {
        for (DiagramElement diagramElement : elementsForRemoval) {
            ApplicationFramework.treeModel.getObject().removeNodeFromParent(diagramElement);
        }
    }

    @Override
    public void undoCommand() {
        for (DiagramElement diagramElement : elementsForRemoval) {
            ApplicationFramework.treeModel.getObject().insertNodeInto(diagramElement, diagramView.diagram);
        }
    }
}
