package ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

public class InterClassPainter implements ElementPainter {

    protected final int curve = 15;
    public final InterClass model;
    public Shape shape;
    private final Dimension minimum = new Dimension(50, 50);
    protected Spacer spacer = new Spacer(25);
    protected String longestString = "";

    public InterClassPainter(InterClass model) {
        this.model = model;
    }

    @Override
    public void paint(Graphics2D g) {
        g.setPaint(model.getPaint());
        g.setStroke(new BasicStroke(model.getStroke()));
    }

    @Override
    public DiagramElement elementAt(Point point) {
        if (shape.contains(point)) return model;
        return null;
    }

    @Override
    public DiagramElement elementAt(Shape s) {
        if (shape.intersects(s.getBounds2D())) return model;
        return null;
    }

    @Override
    public void approxSize() {
    }

    protected void printNameBoundary(Graphics2D g) {
        evalSize(g);
        g.draw(shape);
        spacer.reset();
    }

    protected void evalSize(Graphics2D g){
        Point location = model.getPosition();
        Dimension size = model.getSize();

        Font font = new Font("Helvetica", Font.PLAIN, 12);
        Canvas c = new Canvas();

        FontMetrics fm = g == null? c.getFontMetrics(font) : g.getFontMetrics();

        int nameWidth = fm.getStringBounds(model.getName(), g).getBounds().width;
        size.width = fm.getStringBounds(longestString, g).getBounds().width + 50;
        size.width = Math.max(nameWidth + 10, size.width);
        size.width = Math.max(minimum.width, size.width);

        Point modelCenter = new Point(location.x + model.getSize().width / 2, location.y + model.getSize().height / 2);
        Point namePosition = new Point(modelCenter.x - nameWidth / 2, model.getPosition().y + 15);
        if(g != null)
            g.drawString(model.getName(), namePosition.x, namePosition.y);

        size.height = Math.max(spacer.getSum(), minimum.width);
        model.setSize(size);
        shape = new RoundRectangle2D.Double(location.getX(), location.getY(), size.width, size.height, curve, curve);
    }

    protected static class Spacer {
        public final int increment;
        private int sum;

        public Spacer(int increment) {
            this.increment = increment;
        }

        public void increment() {
            sum += increment;
        }

        public int getSum() {
            return sum;
        }

        public void reset(){
            sum = 0;
        }
    }
}
