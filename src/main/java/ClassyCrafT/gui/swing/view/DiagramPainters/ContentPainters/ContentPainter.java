package ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.ClassContent;

import java.awt.*;

public abstract class ContentPainter {
    public abstract void paint(Graphics2D g, ClassContent element, Point p);
}
