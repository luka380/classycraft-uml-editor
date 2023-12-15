package ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.ClassContent;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.model.DiagramElements.Metod;
import ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters.MethodPainter;

import java.awt.*;

public class InterfacePainter extends InterClassPainter {
    public InterfacePainter(InterClass model) {
        super(model);
    }

    @Override
    public void paint(Graphics2D g) {
        super.paint(g);

        Interfejs inteface = (Interfejs) diagramElement;
        Point point = inteface.getPosition();

        MethodPainter mp = new MethodPainter();

        spacer.increment();

        for (Metod content : inteface.getListOfMethods()) {
            mp.paint(g, content, new Point(point.x, point.y + spacer.getSum()));
            longestString = Math.max(content.toString().length(), longestString.length()) == longestString.length() ? longestString : content.toString();
            spacer.increment();
        }
        printNameBoundary(g);
    }

    @Override
    public void approxSize() {
        Interfejs interfejs = (Interfejs) diagramElement;

        spacer.increment();

        for (ClassContent content : interfejs.getListOfMethods()) {
            spacer.increment();
            longestString = Math.max(content.toString().length() + 50, longestString.length()) == longestString.length() ? longestString : content.toString();
        }

        evalSize(null);
        spacer.reset();
    }
}
