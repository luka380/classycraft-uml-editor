package ClassyCrafT.gui.swing.view.DiagramPainters;

import java.awt.*;
import java.util.function.Consumer;

public class TemporaryPainter extends AbstractElementPainter {
    private final Consumer<Graphics2D> consumer;

    public TemporaryPainter(Consumer<Graphics2D> consumer) {
        this.consumer = consumer;
    }

    @Override
    public void paint(Graphics2D g) {
        consumer.accept(g);
    }

    @Override
    public void approxSize() {

    }
}
