package ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.ClassContent;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters.AttributePainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters.MethodPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;

public class ClassPainter extends InterClassPainter {
    public ClassPainter(InterClass model) {
        super(model);
    }

    @Override
    public void paint(Graphics2D g) {
        super.paint(g);

        Klasa klasa = (Klasa) diagramElement;
        Point point = klasa.getPosition();

        MethodPainter mp = new MethodPainter();
        AttributePainter ap = new AttributePainter();

        boolean line = false;
        int liney = 0;
        spacer.increment();

        for (ClassContent content : klasa.getClassContents()) {
            if (content instanceof Atribut) {
                ap.paint(g, content, new Point(point.x, point.y + spacer.getSum()));
            }
            else {
                if (!line) {
                    liney = point.y + spacer.getSum() - 2;
                    line = true;
                }
                mp.paint(g, content, new Point(point.x, point.y + spacer.getSum()));
            }
            spacer.increment();
            longestString = Math.max(content.toString().length() + 50, longestString.length()) == longestString.length() ? longestString : content.toString();
        }
        printNameBoundary(g);
        if(line)
            drawLine(g, new Point(point.x, liney));
    }

    @Override
    public void approxSize() {
        Klasa klasa = (Klasa) diagramElement;

        spacer.increment();

        for (ClassContent content : klasa.getClassContents()) {
            spacer.increment();
            longestString = Math.max(content.toString().length() + 50, longestString.length()) == longestString.length() ? longestString : content.toString();
        }

        evalSize(null);
        spacer.reset();
    }

    private void drawLine(Graphics2D g, Point point){
        g.setStroke(new BasicStroke(1));
        g.drawLine(point.x, point.y, point.x + ((InterClass)diagramElement).getSize().width, point.y);
        g.setStroke(new BasicStroke(2));
    }
}
