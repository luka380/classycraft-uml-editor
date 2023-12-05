package ClassyCrafT.Patterns.State.States;

import ClassyCrafT.Patterns.State.State;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.event.MouseEvent;

public class DeleteState implements State {
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        DiagramElement el = null;
        for (ElementPainter p : diagramView.painters) {
            if ((el = p.elementAt(e.getPoint())) == null)
                continue;

            CTreeItem itemEquivalent = ApplicationFramework.treeModel.getObject().findItemEquivalent(el);
            ApplicationFramework.treeModel.getObject().removeNodeFromParent(itemEquivalent);
        }
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {

    }
}
