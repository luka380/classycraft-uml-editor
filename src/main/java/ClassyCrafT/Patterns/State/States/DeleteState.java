package ClassyCrafT.Patterns.State.States;

import ClassyCrafT.Patterns.State.State;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ConnectionPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DeleteState implements State {
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        for (ElementPainter p : diagramView.painters) {
            DiagramElement el = null;
            if ((el = p.elementAt(e.getPoint())) == null)
                continue;
            else {
                DiagramElement finalEl = el;
                List<ElementPainter> d = diagramView.painters.stream().filter((painter) -> painter instanceof ConnectionPainter).filter((pain) -> ((ConnectionPainter) pain).connection.to.equals(finalEl) || ((ConnectionPainter) pain).connection.from.equals(finalEl)).collect(Collectors.toList());

                CTreeItem itemEquivalent = ApplicationFramework.treeModel.getObject().findItemEquivalent(el);
                ApplicationFramework.treeModel.getObject().removeNodeFromParent(itemEquivalent);

                for (ElementPainter elp : d) {
                    CTreeItem itemEquivalent1 = ApplicationFramework.treeModel.getObject().findItemEquivalent(((ConnectionPainter) elp).connection);
                    ApplicationFramework.treeModel.getObject().removeNodeFromParent(itemEquivalent1);
                }
            }
        }
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {

    }
}
