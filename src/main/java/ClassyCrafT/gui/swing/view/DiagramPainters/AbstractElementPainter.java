package ClassyCrafT.gui.swing.view.DiagramPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;

import java.awt.*;

public abstract class AbstractElementPainter implements ElementPainter {

    public DiagramElement diagramElement;
    public Shape shape;

    public AbstractElementPainter(DiagramElement diagramElement) {
        this.diagramElement = diagramElement;
    }

    @Override
    public DiagramElement elementAt(Point point) {
        if (this.shape == null)
            this.approxSize();
        if (this.shape.contains(point))
            return this.diagramElement;
        return null;
    }

    @Override
    public DiagramElement elementAt(Shape s) {
        if (this.shape == null)
            this.approxSize();
        if (this.shape.getBounds2D().intersects(s.getBounds2D()))
            return this.diagramElement;
        return null;
    }
}
