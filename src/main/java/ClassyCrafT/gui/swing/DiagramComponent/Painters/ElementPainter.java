package ClassyCrafT.gui.swing.DiagramComponent.Painters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;

import java.awt.*;

public interface ElementPainter {

    void paint(Graphics2D g);

    DiagramElement elementAt(Point point);

    DiagramElement elementAt(Shape s);
}
