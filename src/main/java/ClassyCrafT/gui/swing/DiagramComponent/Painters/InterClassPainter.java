package ClassyCrafT.gui.swing.DiagramComponent.Painters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.InterClass;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

public class InterClassPainter implements ElementPainter {

    protected final int curveX = 40;
    protected final int curveY = 40;
    public InterClass model;
    protected Shape shape;

    public InterClassPainter(InterClass model) {
        this.model = model;
    }

    @Override
    public void paint(Graphics2D g) {
        Point point = model.getPosition();
        Dimension dimension = model.getSize();

        RoundRectangle2D rr = new RoundRectangle2D.Double(point.getX(), point.getY(), dimension.width, dimension.height, curveX, curveY);

        g.setColor(Color.BLACK);
        g.draw(rr);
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
