package ClassyCrafT.gui.swing.DiagramComponent.Painters.ContentPainters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.ClassContent;

import java.awt.*;

public abstract class ContentPainter {
    public abstract void paint(Graphics2D g, ClassContent element, Point p);
}
