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
    boolean wasDragged = false;
    Point start;
    ElementPainter tempp;

    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        wasDragged = false;
        start = e.getPoint();
        selectedElements.clear();
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {
        if (wasDragged) {
            diagramView.painters.remove(tempp);
            selectedElements.clear();

            Rectangle2D rectangle2D = new Rectangle2D.Double(Double.min(e.getX(), start.getX()), Double.min(e.getY(), start.getY()), Math.abs(e.getX() - start.getX()), Math.abs(e.getY() - start.getY()));
            diagramView.elementAt(rectangle2D).ifPresent(a -> {
                ((AbstractElementPainter) a).diagramElement.setPaint(new Color(78, 176, 219));
                selectedElements.add(a);
            });
        }
        diagramView.paintImmediately(diagramView.panel.getBounds());

        selectedElements.forEach(p -> ((AbstractElementPainter)p).diagramElement.setPaint(Color.BLACK));
        diagramView.selected = selectedElements;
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
