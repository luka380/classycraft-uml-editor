package ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.ClassContent;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Enums.Atribut;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.InterClass;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Klasa;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ContentPainters.AttributePainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ContentPainters.MethodPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.InterClassPainter;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ClassPainter extends InterClassPainter {
    public ClassPainter(InterClass model) {
        super(model);
    }

    @Override
    public void paint(Graphics2D g) {
        int elementspacer = 20;
        Klasa klasa = (Klasa) model;

        Point point = klasa.getPosition();
        Dimension dimension = klasa.getSize();

        RoundRectangle2D rr = new RoundRectangle2D.Double(point.getX(), point.getY(), dimension.width, dimension.height, curveX, curveY);

        g.setPaint(Color.BLACK);
        g.setStroke(new BasicStroke(2));
        g.setColor(Color.BLACK);
        g.draw(rr);
        shape = rr;

        MethodPainter mp = new MethodPainter();
        AttributePainter ap = new AttributePainter();

        boolean line = false;

        for (ClassContent content : klasa.getClassContents()) {
            if (content instanceof Atribut)
                ap.paint(g, content, new Point(point.x, point.y + elementspacer));
            else {
                if (!line)
                    g.drawLine(point.x, point.y + elementspacer - 5, point.x + klasa.getSize().width, point.y + elementspacer - 5);
                line = true;
                mp.paint(g, content, new Point(point.x, point.y + elementspacer));
            }
            elementspacer += 25;
        }
    }

    @Override
    public DiagramElement elementAt(Point point) {
        if (shape.contains(point))
            return model;
        return null;
    }
}
