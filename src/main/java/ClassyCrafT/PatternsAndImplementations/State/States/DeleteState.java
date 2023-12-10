package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.TemporaryPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class DeleteState implements State {

    List<DiagramElement> elementsForRemoval = new ArrayList<>();
    boolean wasDragged = false;
    Rectangle2D area;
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
        if (wasDragged && (area.getX() * area.getY()) > 4) {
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

            ApplicationFramework.treeModel.getObject().removeNodeFromParent(p);
        }
        for (DiagramElement elp : connectionsForRemoval) {
            ApplicationFramework.treeModel.getObject().removeNodeFromParent(elp);
        }
    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {
        wasDragged = true;

        area = new Rectangle2D.Double(Double.min(e.getX(), area.getX()), Double.min(e.getY(), area.getY()), Math.abs(e.getX() - area.getX()), Math.abs(e.getY() - area.getY()));
//        diagramView.setSelectionRectangle(new Rectangle2D.Double(Double.min(x, startX), Double.min(y, startY), Math.abs(x - startX), Math.abs(y - startY)));

        if (tempp != null)
            diagramView.painters.remove(tempp);
        tempp = new TemporaryPainter(g -> {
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
