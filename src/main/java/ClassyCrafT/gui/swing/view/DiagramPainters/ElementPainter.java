package ClassyCrafT.gui.swing.view.DiagramPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;

import java.awt.*;

public interface ElementPainter {

    void paint(Graphics2D g);

    DiagramElement elementAt(Point point);

    DiagramElement elementAt(Shape s);

    void approxSize();
}
