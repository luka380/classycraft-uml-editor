package ClassyCrafT.gui.swing.view.DiagramPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;

import java.awt.*;
import java.util.function.Consumer;

public class TemporaryPainter implements ElementPainter {
    private final Consumer<Graphics2D> consumer;

    public TemporaryPainter(Consumer<Graphics2D> consumer) {
        this.consumer = consumer;
    }

    @Override
    public void paint(Graphics2D g) {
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
