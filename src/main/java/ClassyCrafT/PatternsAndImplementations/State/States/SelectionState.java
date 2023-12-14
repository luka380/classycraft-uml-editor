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

public class SelectionState implements State {
    List<DiagramElement> selectedElements = new ArrayList<>();
    boolean wasDragged = false;
    Point start;
    ElementPainter tempp;
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        wasDragged = false;
        selectedElements.clear();
        for (ElementPainter p : diagramView.painters) {
            DiagramElement el;
            if ((el = p.elementAt(e.getPoint())) != null)
                selectedElements.add(el);
        }
        start = e.getPoint();
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {
        if (wasDragged) {
            diagramView.painters.remove(tempp);
            selectedElements.clear();
            for (ElementPainter p : diagramView.painters) {
                DiagramElement el;

                if ((el = p.elementAt(new Rectangle2D.Double(Double.min(e.getX(), start.getX()), Double.min(e.getY(), start.getY()), Math.abs(e.getX() - start.getX()), Math.abs(e.getY() - start.getY())))) != null) {
                    el.setPaint(new Color(78, 176, 219));
                    selectedElements.add(el);
                }
            }
        }
        diagramView.paintImmediately(diagramView.panel.getBounds());
        selectedElements.forEach(p->p.setPaint(Color.BLACK));
    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {
        wasDragged = true;
        Rectangle2D area = new Rectangle2D.Double(Double.min(e.getX(), start.getX()), Double.min(e.getY(), start.getY()), Math.abs(e.getX() - start.getX()), Math.abs(e.getY() - start.getY()));

        if (tempp != null)
            diagramView.painters.remove(tempp);
        tempp = new TemporaryPainter(g -> {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            float[] dashPattern = {5f};
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dashPattern, 0f));
            g.setPaint(new Color(78, 176, 219));
            g.fill(area);
            g.setColor(Color.BLACK);
            g.draw(area);
        });
        diagramView.painters.add(tempp);
        diagramView.repaint();
    }

    @Override
    public void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
