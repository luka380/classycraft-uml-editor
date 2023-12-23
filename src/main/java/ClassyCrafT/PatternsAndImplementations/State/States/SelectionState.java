package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.TemporaryPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

public class SelectionState implements State {
    List<ElementPainter> selectedElements = new ArrayList<>();
    Point start;
    ElementPainter tempp;

    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        start = e.getPoint();
        selectedElements.clear();
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        diagramView.painters.remove(tempp);

        Rectangle2D rectangle2D = new Rectangle2D.Double(Double.min(e.getX(), start.getX()), Double.min(e.getY(), start.getY()), Math.abs(e.getX() - start.getX()), Math.abs(e.getY() - start.getY()));
        diagramView.elementListAt(rectangle2D).forEach(a -> {
            ((AbstractElementPainter) a).diagramElement.setPaint(new Color(78, 176, 219));
            selectedElements.add(a);
        });

        if (selectedElements.isEmpty()) {
            diagramView.elementAt(start).ifPresent(a -> {
                ((AbstractElementPainter) a).diagramElement.setPaint(new Color(78, 176, 219));
                selectedElements.add(a);
            });
        }
        diagramView.paintImmediately(diagramView.panel.getBounds());

        selectedElements.forEach(p -> ((AbstractElementPainter) p).diagramElement.setPaint(Color.BLACK));
        diagramView.selected.clear();
        diagramView.selected.addAll(selectedElements);
    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {
        Rectangle2D area = new Rectangle2D.Double(Double.min(e.getX(), start.getX()), Double.min(e.getY(), start.getY()), Math.abs(e.getX() - start.getX()), Math.abs(e.getY() - start.getY()));

        if (tempp != null)
            diagramView.painters.remove(tempp);

        tempp = new TemporaryPainter(area);
        diagramView.painters.add(tempp);
        diagramView.repaint();
    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
