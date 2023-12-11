package ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.*;
import ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters.AttributePainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters.MethodPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.InterClassPainter;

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
        FontMetrics fm = g.getFontMetrics();
        dimension.width = fm.getStringBounds(klasa.longestString, g).getBounds().width;
        dimension.width = Math.max(fm.getStringBounds(klasa.getName(), g).getBounds().width, dimension.width);

        g.setPaint(Color.BLACK);
        g.setStroke(new BasicStroke(2));
        g.setColor(Color.BLACK);

        MethodPainter mp = new MethodPainter();
        AttributePainter ap = new AttributePainter();

        g.drawString(klasa.getName(), point.x, point.y + elementspacer);
        elementspacer += 25;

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

        dimension.height = elementspacer;

        RoundRectangle2D rr = new RoundRectangle2D.Double(point.getX(), point.getY(), dimension.width, dimension.height, curveX, curveY);
        g.draw(rr);
        shape = rr;
    }

    @Override
    public DiagramElement elementAt(Point point) {
        if (shape.contains(point))
            return model;
        return null;
    }
}
