package ClassyCrafT.gui.swing.view.DiagramPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

public class InterClassPainter implements ElementPainter {

    protected final int curve = 40;
    public InterClass model;
    protected Shape shape;

    public InterClassPainter(InterClass model) {
        this.model = model;
    }

    @Override
    public void paint(Graphics2D g) {
        g.setColor(Color.BLACK);
    }

    @Override
    public DiagramElement elementAt(Point point) {
        if (shape.contains(point))
            return model;
        return null;
    }

    @Override
    public DiagramElement elementAt(Shape s) {
        if (shape.intersects((Rectangle2D) s))
            return model;
        return null;
    }
}
