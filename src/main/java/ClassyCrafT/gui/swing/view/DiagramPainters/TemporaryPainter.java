package ClassyCrafT.gui.swing.view.DiagramPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.function.Consumer;

public class TemporaryPainter implements ElementPainter {
    private final Rectangle2D area;
    private final Consumer<Graphics2D> consumer;

    public TemporaryPainter(Consumer<Graphics2D> consumer) {
        this.consumer = consumer;
        this.area = null;
    }

    public TemporaryPainter(Rectangle2D rectangle2D) {
        this.area = rectangle2D;
        this.consumer = null;
    }

    @Override
    public void paint(Graphics2D g) {
        if(consumer == null) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            float[] dashPattern = {5f};
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dashPattern, 0f));
            g.setPaint(new Color(78, 176, 219));
            g.fill(area);
            g.setColor(Color.BLACK);
            g.draw(area);
        }
        else
            consumer.accept(g);
    }

    @Override
    public DiagramElement elementAt(Point point) {
        return null;
    }

    @Override
    public DiagramElement elementAt(Shape s) {
        return null;
    }

    @Override
    public void approxSize() {

    }
}
