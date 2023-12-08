package ClassyCrafT.Patterns.State.States;

import ClassyCrafT.Patterns.State.State;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Connection;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.AbstractElementPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ConnectionPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.TemporaryPainter;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class DeleteState implements State {

    List<DiagramElement> elementsForRemoval = new ArrayList<>();
    boolean wasDragged = false;
    Rectangle area;
    ElementPainter tempp;

    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        wasDragged = false;
        elementsForRemoval = new ArrayList<>();
        for (ElementPainter p : diagramView.painters) {
            DiagramElement el;

            if ((el = p.elementAt(e.getPoint())) != null) {
                elementsForRemoval.add(el);
            }
        }
        area = new Rectangle(e.getPoint());
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {
        if (wasDragged && (area.x * area.y) > 4) {
            diagramView.painters.remove(tempp);
            diagramView.repaint();
            elementsForRemoval = new ArrayList<>();
            for (ElementPainter p : diagramView.painters) {
                DiagramElement el;

                if ((el = p.elementAt(area)) != null) {
                    elementsForRemoval.add(el);
                }
            }
        }

        Set<DiagramElement> connectionsForRemoval = new HashSet<>();
        for (DiagramElement p : elementsForRemoval) {
            connectionsForRemoval.addAll(diagramView.painters.stream().
                    filter((painter) -> painter instanceof ConnectionPainter).map(Mappers::getDiagramElementsFromPainter).
                    filter(pain -> ((Connection) pain).to.equals(p) || ((Connection) pain).from.equals(p)).
                    collect(Collectors.toSet()));

            CTreeItem itemEquivalent = ApplicationFramework.treeModel.getObject().findItemEquivalent(p);
            ApplicationFramework.treeModel.getObject().removeNodeFromParent(itemEquivalent);
        }
        for (DiagramElement elp : connectionsForRemoval) {
            CTreeItem itemEquivalent1 = ApplicationFramework.treeModel.getObject().findItemEquivalent(elp);
            if (itemEquivalent1 != null)
                ApplicationFramework.treeModel.getObject().removeNodeFromParent(itemEquivalent1);
        }
    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {
        wasDragged = true;

        area.width = Math.abs(area.x - e.getX());
        area.height = Math.abs(area.y - e.getY());

        if(tempp != null)
            diagramView.painters.remove(tempp);
        tempp = new TemporaryPainter(g->{
            float[] dashPattern = {10f};
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dashPattern, 0f));
            g.draw(area);
        });
        diagramView.painters.add(tempp);
        diagramView.repaint();
    }

    @Override
    public void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
