package ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class InterClassPainter extends AbstractElementPainter {

    protected final int curve = 15;
    private final Dimension minimum = new Dimension(50, 50);
    protected Spacer spacer = new Spacer(25);
    protected String longestString = "";

    public InterClassPainter(InterClass interClass) {
        super(interClass);
    }

    @Override
    public void paint(Graphics2D g) {
        g.setPaint(diagramElement.getPaint());
        g.setStroke(new BasicStroke(diagramElement.getStroke()));
    }

    @Override
    public void approxSize() {

    }

    protected void printNameBoundary(Graphics2D g) {
        InterClass model = (InterClass) diagramElement;

        Point location = model.getPosition();
        Dimension size = model.getSize();

        FontMetrics fm = g.getFontMetrics();

        int nameWidth = fm.getStringBounds(model.getName(), g).getBounds().width;
        size.width = fm.getStringBounds(longestString, g).getBounds().width + 50;
        size.width = Math.max(nameWidth + 10, size.width);
        size.width = Math.max(minimum.width, size.width);

        Point modelCenter = new Point(location.x + model.getSize().width / 2, location.y + model.getSize().height / 2);
        Point namePosition = new Point(modelCenter.x - nameWidth / 2, model.getPosition().y + 15);
        g.drawString(model.getName(), namePosition.x, namePosition.y);

        size.height = Math.max(spacer.getSum(), minimum.width);
        this.shape = new RoundRectangle2D.Double(location.getX(), location.getY(), size.width, size.height, curve, curve);
        g.draw(shape);
        spacer.reset();
        model.setSize(size);
    }

    public void evalSize() {
        InterClass model = (InterClass) diagramElement;

        Point location = model.getPosition();
        Dimension size = model.getSize();

        Font font = new Font("Helvetica", Font.PLAIN, 12);
        Canvas c = new Canvas();

        FontMetrics fm = c.getFontMetrics(font);

        int nameWidth = fm.getStringBounds(model.getName(), null).getBounds().width;
        size.width = fm.getStringBounds(longestString, null).getBounds().width + 50;
        size.width = Math.max(nameWidth + 10, size.width);
        size.width = Math.max(minimum.width, size.width);

        size.height = Math.max(spacer.getSum(), minimum.width);
        this.shape = new RoundRectangle2D.Double(location.getX(), location.getY(), size.width, size.height, curve, curve);
        model.setSize(size);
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

        public void reset() {
            sum = 0;
        }
    }
}
